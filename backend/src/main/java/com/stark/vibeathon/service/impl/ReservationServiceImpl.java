package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.CreateReservationRequest;
import com.stark.vibeathon.dto.DashboardSummaryResponse;
import com.stark.vibeathon.dto.DashboardSummaryResponse.DailyVolumePoint;
import com.stark.vibeathon.dto.DashboardSummaryResponse.HourlyVolumePoint;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.ReservationResponse;
import com.stark.vibeathon.dto.UpdateReservationRequest;
import com.stark.vibeathon.dto.WalkInRequest;
import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.NotificationType;
import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.RestaurantSetting;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.entity.WaitlistStatus;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.exception.ConflictException;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.repository.WaitlistRepository;
import com.stark.vibeathon.service.NotificationService;
import com.stark.vibeathon.service.ReservationService;
import com.stark.vibeathon.service.RestaurantSettingService;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final DiningTableRepository diningTableRepository;
    private final WaitlistRepository waitlistRepository;
    private final UserRepository userRepository;
    private final RestaurantSettingService restaurantSettingService;
    private final NotificationService notificationService;
    private final TableAllocationHelper allocationHelper;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        List<DiningTable> activeTables = diningTableRepository.findByActiveTrueOrderByCapacityAscTableNumberAsc();
        LocalDate today = LocalDate.now();
        LocalDate windowStart = today.minusDays(5);
        LocalDate windowEnd = today.plusDays(1);
        List<Reservation> windowReservations = reservationRepository
                .findByReservationDateBetweenOrderByReservationDateAscStartTimeAsc(windowStart, windowEnd);

        List<Reservation> todays = windowReservations.stream()
                .filter(r -> r.getReservationDate().equals(today))
                .toList();

        long totalTables = activeTables.size();
        long availableTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.AVAILABLE).count();
        long occupiedTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.OCCUPIED).count();
        long reservedTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.RESERVED).count();
        long cleaningTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.CLEANING).count();

        long todaysReservations = todays.stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .count();
        long waitingGuests = waitlistRepository.countByStatus(WaitlistStatus.WAITING);

        List<ReservationResponse> todaysSchedule = todays.stream()
                .filter(r -> r.getStatus().isActiveSlot())
                .limit(10)
                .map(DtoMapper::toReservationResponse)
                .toList();

        Map<LocalDate, List<Reservation>> byDate = new LinkedHashMap<>();
        for (LocalDate d = windowStart; !d.isAfter(windowEnd); d = d.plusDays(1)) {
            byDate.put(d, new ArrayList<>());
        }
        for (Reservation r : windowReservations) {
            byDate.computeIfPresent(r.getReservationDate(), (k, list) -> {
                list.add(r);
                return list;
            });
        }

        List<DailyVolumePoint> dailyBookings = byDate.entrySet().stream()
                .map(entry -> {
                    List<Reservation> dayList = entry.getValue();
                    long completed = dayList.stream().filter(r -> r.getStatus() == ReservationStatus.COMPLETED).count();
                    long active = dayList.stream().filter(r -> r.getStatus().isActiveSlot()).count();
                    long cancelled = dayList.stream()
                            .filter(r -> r.getStatus() == ReservationStatus.CANCELLED || r.getStatus() == ReservationStatus.NO_SHOW)
                            .count();
                    return DailyVolumePoint.builder()
                            .date(entry.getKey())
                            .total(dayList.size())
                            .completed(completed)
                            .active(active)
                            .cancelledOrNoShow(cancelled)
                            .build();
                })
                .toList();

        Map<Integer, Long> hourMap = new TreeMap<>();
        for (int h = 11; h <= 22; h++) {
            hourMap.put(h, 0L);
        }
        for (Reservation r : windowReservations) {
            if (r.getStatus() != ReservationStatus.CANCELLED) {
                hourMap.merge(r.getStartTime().getHour(), 1L, Long::sum);
            }
        }
        List<HourlyVolumePoint> hourlyLoad = hourMap.entrySet().stream()
                .map(e -> HourlyVolumePoint.builder()
                        .hour(String.format("%02d:00", e.getKey()))
                        .bookings(e.getValue())
                        .build())
                .toList();

        return DashboardSummaryResponse.builder()
                .totalTables(totalTables)
                .availableTables(availableTables)
                .occupiedTables(occupiedTables)
                .reservedTables(reservedTables)
                .cleaningTables(cleaningTables)
                .todaysReservations(todaysReservations)
                .waitingGuests(waitingGuests)
                .todaysSchedule(todaysSchedule)
                .dailyBookings(dailyBookings)
                .hourlyLoad(hourlyLoad)
                .build();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponse createReservation(Long employeeId, CreateReservationRequest request) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee account not found"));

        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        allocationHelper.validateSlotRequest(
                request.getReservationDate(),
                request.getStartTime(),
                request.getPartySize(),
                setting
        );

        LocalDateTime startDT = LocalDateTime.of(request.getReservationDate(), request.getStartTime());
        LocalDateTime endDT = startDT.plusMinutes(setting.getDefaultDurationMinutes());

        DiningTable allocatedTable = allocationHelper.lockAndAllocateTable(
                startDT,
                endDT,
                request.getPartySize(),
                request.getTableId(),
                null,
                false
        );

        Reservation reservation = Reservation.builder()
                .confirmationCode(allocationHelper.generateUniqueConfirmationCode())
                .guestName(request.getGuestName().trim())
                .guestPhone(trimToNull(request.getGuestPhone()))
                .walkIn(false)
                .createdByEmployee(employee)
                .table(allocatedTable)
                .partySize(request.getPartySize())
                .reservationDate(request.getReservationDate())
                .startTime(request.getStartTime())
                .endTime(endDT.toLocalTime())
                .startDateTime(startDT)
                .endDateTime(endDT)
                .status(ReservationStatus.CONFIRMED)
                .specialRequests(trimToNull(request.getSpecialRequests()))
                .build();

        return DtoMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponse createWalkIn(Long employeeId, WalkInRequest request) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee account not found"));

        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        if (request.getPartySize() < 1 || request.getPartySize() > setting.getMaxPartySize()) {
            throw new BadRequestException("Party size must be between 1 and " + setting.getMaxPartySize());
        }

        LocalDateTime nowDT = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDateTime endDT = nowDT.plusMinutes(setting.getDefaultDurationMinutes());

        DiningTable allocatedTable = allocationHelper.lockAndAllocateTable(
                nowDT,
                endDT,
                request.getPartySize(),
                request.getTableId(),
                null,
                true
        );

        Instant nowInstant = Instant.now();
        Reservation reservation = Reservation.builder()
                .confirmationCode(allocationHelper.generateUniqueConfirmationCode())
                .guestName(request.getGuestName().trim())
                .guestPhone(trimToNull(request.getGuestPhone()))
                .walkIn(true)
                .createdByEmployee(employee)
                .updatedByStaff(employee)
                .table(allocatedTable)
                .partySize(request.getPartySize())
                .reservationDate(nowDT.toLocalDate())
                .startTime(nowDT.toLocalTime())
                .endTime(endDT.toLocalTime())
                .startDateTime(nowDT)
                .endDateTime(endDT)
                .status(ReservationStatus.SEATED)
                .checkedInAt(nowInstant)
                .seatedAt(nowInstant)
                .specialRequests(trimToNull(request.getNotes()))
                .build();

        allocatedTable.setStatus(TableStatus.OCCUPIED);
        diningTableRepository.save(allocatedTable);

        return DtoMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long reservationId, AuthenticatedUser currentUser) {
        Reservation reservation = reservationRepository.findWithDetailsById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return DtoMapper.toReservationResponse(reservation);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponse updateReservation(
            Long reservationId,
            AuthenticatedUser currentUser,
            UpdateReservationRequest request
    ) {
        Reservation reservation = reservationRepository.findWithDetailsById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be modified");
        }

        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        allocationHelper.validateSlotRequest(
                request.getReservationDate(),
                request.getStartTime(),
                request.getPartySize(),
                setting
        );

        LocalDateTime startDT = LocalDateTime.of(request.getReservationDate(), request.getStartTime());
        LocalDateTime endDT = startDT.plusMinutes(setting.getDefaultDurationMinutes());

        DiningTable allocatedTable = allocationHelper.lockAndAllocateTable(
                startDT,
                endDT,
                request.getPartySize(),
                request.getTableId(),
                reservation.getId(),
                false
        );

        reservation.setGuestName(request.getGuestName().trim());
        reservation.setGuestPhone(trimToNull(request.getGuestPhone()));
        reservation.setTable(allocatedTable);
        reservation.setPartySize(request.getPartySize());
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(endDT.toLocalTime());
        reservation.setStartDateTime(startDT);
        reservation.setEndDateTime(endDT);
        reservation.setSpecialRequests(trimToNull(request.getSpecialRequests()));
        assignStaffActor(reservation, currentUser.getUserId());

        Reservation saved = reservationRepository.save(reservation);
        notifyIfLinkedCustomer(
                saved,
                NotificationType.RESERVATION_UPDATED,
                "Reservation Updated (" + saved.getConfirmationCode() + ")",
                "Scheduled for " + saved.getReservationDate() + " at " + saved.getStartTime()
                        + " on Table " + allocatedTable.getTableNumber() + "."
        );

        return DtoMapper.toReservationResponse(saved);
    }

    @Override
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId, AuthenticatedUser currentUser) {
        Reservation reservation = reservationRepository.findWithDetailsById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED
                && reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new ConflictException("Only confirmed or checked-in reservations can be cancelled");
        }

        DiningTable table = diningTableRepository.findActiveByIdForUpdate(reservation.getTable().getId())
                .orElse(reservation.getTable());

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelledAt(Instant.now());
        assignStaffActor(reservation, currentUser.getUserId());

        if (table.getStatus() == TableStatus.RESERVED) {
            table.setStatus(TableStatus.AVAILABLE);
            diningTableRepository.save(table);
        }

        Reservation saved = reservationRepository.save(reservation);
        notifyIfLinkedCustomer(
                saved,
                NotificationType.RESERVATION_CANCELLED,
                "Reservation Cancelled (" + saved.getConfirmationCode() + ")",
                "Reservation for " + saved.getReservationDate() + " at " + saved.getStartTime() + " was cancelled."
        );

        return DtoMapper.toReservationResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ReservationResponse> getStaffReservations(
            LocalDate date,
            ReservationStatus status,
            String search,
            int page,
            int size
    ) {
        Specification<Reservation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (date != null) {
                predicates.add(cb.equal(root.get("reservationDate"), date));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                var tableJoin = root.join("table", JoinType.INNER);
                var customerJoin = root.join("customer", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("confirmationCode")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("guestName"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("guestPhone"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(customerJoin.get("fullName"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(customerJoin.get("phone"), "")), pattern),
                        cb.like(cb.lower(tableJoin.get("tableNumber")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<Reservation> result = reservationRepository.findAll(
                spec,
                PageRequest.of(page, size, Sort.by(Sort.Order.desc("reservationDate"), Sort.Order.asc("startTime")))
        );
        return PagedResponse.from(result, DtoMapper::toReservationResponse);
    }

    @Override
    @Transactional
    public ReservationResponse checkInReservation(Long reservationId, Long staffUserId) {
        Reservation reservation = loadReservationForStaffAction(reservationId);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only CONFIRMED reservations can be checked in");
        }

        DiningTable table = diningTableRepository.findActiveByIdForUpdate(reservation.getTable().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned dining table not found"));

        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setCheckedInAt(Instant.now());
        assignStaffActor(reservation, staffUserId);

        if (table.getStatus() == TableStatus.AVAILABLE) {
            table.setStatus(TableStatus.RESERVED);
            diningTableRepository.save(table);
        }

        return DtoMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponse seatReservation(Long reservationId, Long staffUserId) {
        Reservation reservation = loadReservationForStaffAction(reservationId);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED
                && reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new ConflictException("Only confirmed or checked-in reservations can be seated");
        }

        DiningTable table = diningTableRepository.findActiveByIdForUpdate(reservation.getTable().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned dining table not found"));

        if (table.getStatus() == TableStatus.OCCUPIED) {
            throw new ConflictException("Table " + table.getTableNumber() + " is currently occupied by another party");
        }
        if (table.getStatus() == TableStatus.CLEANING) {
            throw new ConflictException("Table " + table.getTableNumber() + " is currently being cleaned");
        }

        Instant now = Instant.now();
        if (reservation.getCheckedInAt() == null) {
            reservation.setCheckedInAt(now);
        }
        reservation.setStatus(ReservationStatus.SEATED);
        reservation.setSeatedAt(now);
        assignStaffActor(reservation, staffUserId);

        table.setStatus(TableStatus.OCCUPIED);
        diningTableRepository.save(table);

        return DtoMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponse completeReservation(Long reservationId, Long staffUserId) {
        Reservation reservation = loadReservationForStaffAction(reservationId);
        if (reservation.getStatus() != ReservationStatus.SEATED) {
            throw new ConflictException("Only SEATED reservations can be marked as completed");
        }

        DiningTable table = diningTableRepository.findActiveByIdForUpdate(reservation.getTable().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Assigned dining table not found"));

        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setCompletedAt(Instant.now());
        assignStaffActor(reservation, staffUserId);

        table.setStatus(TableStatus.CLEANING);
        diningTableRepository.save(table);

        return DtoMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponse markNoShow(Long reservationId, Long staffUserId) {
        Reservation reservation = loadReservationForStaffAction(reservationId);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED
                && reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new ConflictException("Only confirmed or checked-in reservations can be marked as no-show");
        }

        DiningTable table = diningTableRepository.findActiveByIdForUpdate(reservation.getTable().getId())
                .orElse(reservation.getTable());

        reservation.setStatus(ReservationStatus.NO_SHOW);
        assignStaffActor(reservation, staffUserId);

        if (table.getStatus() == TableStatus.RESERVED) {
            table.setStatus(TableStatus.AVAILABLE);
            diningTableRepository.save(table);
        }

        return DtoMapper.toReservationResponse(reservationRepository.save(reservation));
    }

    private Reservation loadReservationForStaffAction(Long reservationId) {
        return reservationRepository.findWithDetailsById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    private void assignStaffActor(Reservation reservation, Long staffUserId) {
        if (staffUserId != null) {
            userRepository.findById(staffUserId).ifPresent(reservation::setUpdatedByStaff);
        }
    }

    private void notifyIfLinkedCustomer(
            Reservation reservation,
            NotificationType type,
            String title,
            String message
    ) {
        if (reservation.getCustomer() != null) {
            notificationService.notifyUser(
                    reservation.getCustomer(),
                    type,
                    title,
                    message,
                    "RESERVATION",
                    reservation.getId()
            );
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
