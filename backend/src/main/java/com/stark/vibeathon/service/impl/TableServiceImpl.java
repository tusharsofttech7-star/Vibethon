package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.AvailabilityResponse;
import com.stark.vibeathon.dto.DiningTableRequest;
import com.stark.vibeathon.dto.DiningTableResponse;
import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.RestaurantSetting;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.exception.ConflictException;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import com.stark.vibeathon.service.RestaurantSettingService;
import com.stark.vibeathon.service.TableService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TableServiceImpl implements TableService {

    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantSettingService restaurantSettingService;

    @Override
    @Transactional(readOnly = true)
    public List<DiningTableResponse> getActiveTables(String zone, TableStatus status, Integer minCapacity) {
        Specification<DiningTable> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            if (zone != null && !zone.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("zone")), zone.trim().toLowerCase()));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (minCapacity != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("capacity"), minCapacity));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return diningTableRepository.findAll(spec, Sort.by("tableNumber"))
                .stream()
                .map(table -> DtoMapper.toTableResponse(table, null, null))
                .toList();
    }

    @Override
    @Transactional
    public AvailabilityResponse getAvailability(LocalDate date, LocalTime time, int partySize) {
        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        if (partySize < 1 || partySize > setting.getMaxPartySize()) {
            throw new BadRequestException("Party size must be between 1 and " + setting.getMaxPartySize());
        }

        LocalDateTime startDateTime = LocalDateTime.of(date, time);
        LocalDateTime endDateTime = startDateTime.plusMinutes(setting.getDefaultDurationMinutes());
        LocalDateTime closingBoundary = LocalDateTime.of(date, setting.getCloseTime());

        if (time.isBefore(setting.getOpenTime()) || endDateTime.isAfter(closingBoundary)) {
            throw new BadRequestException(
                    "Selected time slot must fall within restaurant hours ("
                            + setting.getOpenTime() + " to " + setting.getCloseTime() + ")"
            );
        }

        return buildAvailabilityForWindow(date, time, partySize, startDateTime, endDateTime, false, setting);
    }

    @Override
    @Transactional
    public AvailabilityResponse suggestWalkInAvailability(int partySize) {
        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        if (partySize < 1 || partySize > setting.getMaxPartySize()) {
            throw new BadRequestException("Party size must be between 1 and " + setting.getMaxPartySize());
        }

        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDateTime end = now.plusMinutes(setting.getDefaultDurationMinutes());
        return buildAvailabilityForWindow(now.toLocalDate(), now.toLocalTime(), partySize, now, end, true, setting);
    }

    private AvailabilityResponse buildAvailabilityForWindow(
            LocalDate date,
            LocalTime time,
            int partySize,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            boolean requireAvailableStatusNow,
            RestaurantSetting setting
    ) {
        List<DiningTable> activeTables = diningTableRepository.findByActiveTrueOrderByCapacityAscTableNumberAsc();
        Set<Long> bookedTableIds = reservationRepository
                .findOverlappingActiveReservations(startDateTime, endDateTime, DtoMapper.ACTIVE_RESERVATION_STATUSES)
                .stream()
                .map(reservation -> reservation.getTable().getId())
                .collect(Collectors.toSet());

        Long recommendedId = null;
        for (DiningTable table : activeTables) {
            if (isTableEligible(table, partySize, startDateTime, endDateTime, bookedTableIds, requireAvailableStatusNow)) {
                recommendedId = table.getId();
                break;
            }
        }

        final Long chosenRecommendedId = recommendedId;
        List<DiningTableResponse> tableResponses = new ArrayList<>();
        DiningTableResponse recommendedResponse = null;
        int availableCount = 0;

        for (DiningTable table : activeTables) {
            boolean available = isTableEligible(
                    table, partySize, startDateTime, endDateTime, bookedTableIds, requireAvailableStatusNow
            );
            boolean isRecommended = chosenRecommendedId != null && chosenRecommendedId.equals(table.getId());
            if (available) {
                availableCount++;
            }
            DiningTableResponse response = DtoMapper.toTableResponse(table, available, isRecommended);
            if (isRecommended) {
                recommendedResponse = response;
            }
            tableResponses.add(response);
        }

        List<LocalTime> alternativeSlots = (!requireAvailableStatusNow && availableCount == 0)
                ? computeAlternativeSlots(date, time, partySize, activeTables, setting)
                : List.of();

        return AvailabilityResponse.builder()
                .date(date)
                .time(time)
                .endTime(endDateTime.toLocalTime())
                .partySize(partySize)
                .recommendedTable(recommendedResponse)
                .tables(tableResponses)
                .availableCount(availableCount)
                .alternativeSlots(alternativeSlots)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiningTableResponse> getAllTablesAdmin() {
        return diningTableRepository.findAllByOrderByTableNumberAsc()
                .stream()
                .map(table -> DtoMapper.toTableResponse(table, null, null))
                .toList();
    }

    @Override
    @Transactional
    public DiningTableResponse createTable(DiningTableRequest request) {
        String normalizedNumber = request.getTableNumber().trim().toUpperCase();
        if (diningTableRepository.existsByTableNumberIgnoreCase(normalizedNumber)) {
            throw new ConflictException("Table " + normalizedNumber + " already exists");
        }

        DiningTable table = DiningTable.builder()
                .tableNumber(normalizedNumber)
                .capacity(request.getCapacity())
                .zone(request.getZone().trim())
                .posX(request.getPosX())
                .posY(request.getPosY())
                .shape(request.getShape())
                .status(TableStatus.AVAILABLE)
                .active(request.getActive() == null || request.getActive())
                .build();

        return DtoMapper.toTableResponse(diningTableRepository.save(table), null, null);
    }

    @Override
    @Transactional
    public DiningTableResponse updateTable(Long tableId, DiningTableRequest request) {
        DiningTable table = diningTableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found"));

        String normalizedNumber = request.getTableNumber().trim().toUpperCase();
        if (diningTableRepository.existsByTableNumberIgnoreCaseAndIdNot(normalizedNumber, tableId)) {
            throw new ConflictException("Table " + normalizedNumber + " already exists");
        }

        table.setTableNumber(normalizedNumber);
        table.setCapacity(request.getCapacity());
        table.setZone(request.getZone().trim());
        table.setPosX(request.getPosX());
        table.setPosY(request.getPosY());
        table.setShape(request.getShape());
        if (request.getActive() != null) {
            table.setActive(request.getActive());
        }

        return DtoMapper.toTableResponse(diningTableRepository.save(table), null, null);
    }

    @Override
    @Transactional
    public void deleteOrRetireTable(Long tableId) {
        DiningTable table = diningTableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found"));

        if (reservationRepository.existsByTableId(tableId)) {
            if (reservationRepository.existsByTableIdAndStatus(tableId, ReservationStatus.SEATED)) {
                throw new ConflictException("Cannot retire table while guests are currently seated");
            }
            table.setActive(false);
            table.setStatus(TableStatus.AVAILABLE);
            diningTableRepository.save(table);
            return;
        }

        diningTableRepository.delete(table);
    }

    @Override
    @Transactional
    public DiningTableResponse updateTableStatus(Long tableId, TableStatus status) {
        DiningTable table = diningTableRepository.findActiveByIdForUpdate(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found"));

        if (status == TableStatus.AVAILABLE
                && reservationRepository.existsByTableIdAndStatus(tableId, ReservationStatus.SEATED)) {
            throw new ConflictException("Complete the seated reservation on table " + table.getTableNumber() + " before marking it available");
        }

        table.setStatus(status);
        return DtoMapper.toTableResponse(diningTableRepository.save(table), null, null);
    }

    private boolean isTableEligible(
            DiningTable table,
            int partySize,
            LocalDateTime startDT,
            LocalDateTime endDT,
            Set<Long> bookedTableIds,
            boolean requireAvailableStatusNow
    ) {
        if (table.getCapacity() < partySize || bookedTableIds.contains(table.getId())) {
            return false;
        }
        if (requireAvailableStatusNow && table.getStatus() != TableStatus.AVAILABLE) {
            return false;
        }
        return !DtoMapper.isImmediateSlotOccupied(table, startDT, endDT);
    }

    private List<LocalTime> computeAlternativeSlots(
            LocalDate date,
            LocalTime requestedTime,
            int partySize,
            List<DiningTable> activeTables,
            RestaurantSetting setting
    ) {
        List<Reservation> dayReservations = reservationRepository.findActiveByDate(
                date,
                DtoMapper.ACTIVE_RESERVATION_STATUSES
        );

        List<DiningTable> suitableTables = activeTables.stream()
                .filter(t -> t.getCapacity() >= partySize)
                .toList();

        if (suitableTables.isEmpty()) {
            return List.of();
        }

        List<LocalTime> candidates = new ArrayList<>();
        LocalTime cursor = setting.getOpenTime();
        LocalTime latestStart = setting.getCloseTime().minusMinutes(setting.getDefaultDurationMinutes());
        LocalDateTime now = LocalDateTime.now();

        while (!cursor.isAfter(latestStart)) {
            if (!cursor.equals(requestedTime)) {
                LocalDateTime slotStart = LocalDateTime.of(date, cursor);
                if (!slotStart.isBefore(now.minusMinutes(15))) {
                    LocalDateTime slotEnd = slotStart.plusMinutes(setting.getDefaultDurationMinutes());
                    boolean anyTableFree = suitableTables.stream().anyMatch(table -> {
                        if (DtoMapper.isImmediateSlotOccupied(table, slotStart, slotEnd)) {
                            return false;
                        }
                        return dayReservations.stream().noneMatch(r ->
                                r.getTable().getId().equals(table.getId())
                                        && r.getStartDateTime().isBefore(slotEnd)
                                        && r.getEndDateTime().isAfter(slotStart)
                        );
                    });
                    if (anyTableFree) {
                        candidates.add(cursor);
                    }
                }
            }
            cursor = cursor.plusMinutes(setting.getSlotIntervalMinutes());
        }

        candidates.sort((a, b) -> {
            long diffA = Math.abs(java.time.Duration.between(requestedTime, a).toMinutes());
            long diffB = Math.abs(java.time.Duration.between(requestedTime, b).toMinutes());
            return Long.compare(diffA, diffB);
        });

        return candidates.stream().limit(4).toList();
    }
}
