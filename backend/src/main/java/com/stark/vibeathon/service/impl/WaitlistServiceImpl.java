package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.AssignWaitlistTableRequest;
import com.stark.vibeathon.dto.JoinWaitlistRequest;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.WaitlistEntryResponse;
import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.NotificationType;
import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.RestaurantSetting;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.entity.WaitlistEntry;
import com.stark.vibeathon.entity.WaitlistStatus;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.exception.ConflictException;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.repository.WaitlistRepository;
import com.stark.vibeathon.service.NotificationService;
import com.stark.vibeathon.service.RestaurantSettingService;
import com.stark.vibeathon.service.WaitlistService;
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
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WaitlistServiceImpl implements WaitlistService {

    private final WaitlistRepository waitlistRepository;
    private final UserRepository userRepository;
    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantSettingService restaurantSettingService;
    private final NotificationService notificationService;
    private final TableAllocationHelper allocationHelper;

    @Override
    @Transactional
    public WaitlistEntryResponse joinWaitlist(Long employeeId, JoinWaitlistRequest request) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee account not found"));

        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        if (request.getRequestedDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Waitlist date cannot be in the past");
        }
        if (request.getPartySize() < 1 || request.getPartySize() > setting.getMaxPartySize()) {
            throw new BadRequestException("Party size must be between 1 and " + setting.getMaxPartySize());
        }

        WaitlistEntry entry = WaitlistEntry.builder()
                .guestName(request.getGuestName().trim())
                .guestPhone(request.getGuestPhone() != null && !request.getGuestPhone().isBlank()
                        ? request.getGuestPhone().trim()
                        : null)
                .createdByEmployee(employee)
                .requestedDate(request.getRequestedDate())
                .requestedTime(request.getRequestedTime())
                .partySize(request.getPartySize())
                .preferredZone(request.getPreferredZone() != null && !request.getPreferredZone().isBlank()
                        ? request.getPreferredZone().trim()
                        : null)
                .notes(request.getNotes() != null && !request.getNotes().isBlank()
                        ? request.getNotes().trim()
                        : null)
                .status(WaitlistStatus.WAITING)
                .build();

        WaitlistEntry saved = waitlistRepository.save(entry);
        long position = waitlistRepository.countQueuePosition(
                saved.getRequestedDate(),
                WaitlistStatus.WAITING,
                saved.getCreatedAt()
        );
        return DtoMapper.toWaitlistResponse(saved, position);
    }

    @Override
    @Transactional
    public WaitlistEntryResponse cancelWaitlistEntry(Long waitlistId, AuthenticatedUser currentUser) {
        WaitlistEntry entry = waitlistRepository.findWithDetailsById(waitlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found"));

        if (entry.getStatus() != WaitlistStatus.WAITING && entry.getStatus() != WaitlistStatus.NOTIFIED) {
            throw new ConflictException("Only waiting or notified waitlist entries can be cancelled");
        }

        entry.setStatus(WaitlistStatus.CANCELLED);
        return DtoMapper.toWaitlistResponse(waitlistRepository.save(entry), null);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<WaitlistEntryResponse> getStaffWaitlist(
            WaitlistStatus status,
            LocalDate date,
            int page,
            int size
    ) {
        Specification<WaitlistEntry> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (date != null) {
                predicates.add(cb.equal(root.get("requestedDate"), date));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<WaitlistEntry> result = waitlistRepository.findAll(
                spec,
                PageRequest.of(page, size, Sort.by(Sort.Order.asc("createdAt")))
        );
        return PagedResponse.from(result, this::mapWithQueuePosition);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WaitlistEntryResponse assignTable(Long waitlistId, Long staffUserId, AssignWaitlistTableRequest request) {
        WaitlistEntry entry = waitlistRepository.findWithDetailsById(waitlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found"));

        if (entry.getStatus() != WaitlistStatus.WAITING && entry.getStatus() != WaitlistStatus.NOTIFIED) {
            throw new ConflictException("Only WAITING or NOTIFIED waitlist entries can be assigned a table");
        }

        RestaurantSetting setting = restaurantSettingService.getSettingsEntity();
        LocalDate effectiveDate = request.isSeatImmediately()
                ? LocalDate.now()
                : entry.getRequestedDate();
        LocalTime effectiveTime = request.isSeatImmediately()
                ? LocalTime.now().withSecond(0).withNano(0)
                : entry.getRequestedTime();

        LocalDateTime startDT = LocalDateTime.of(effectiveDate, effectiveTime);
        LocalDateTime endDT = startDT.plusMinutes(setting.getDefaultDurationMinutes());

        DiningTable allocatedTable = allocationHelper.lockAndAllocateTable(
                startDT,
                endDT,
                entry.getPartySize(),
                request.getTableId(),
                null,
                request.isSeatImmediately()
        );

        User staffActor = staffUserId != null
                ? userRepository.findById(staffUserId).orElse(null)
                : null;

        String resolvedGuestName = entry.getGuestName() != null
                ? entry.getGuestName()
                : (entry.getCustomer() != null ? entry.getCustomer().getFullName() : "Guest");
        String resolvedGuestPhone = entry.getGuestPhone() != null
                ? entry.getGuestPhone()
                : (entry.getCustomer() != null ? entry.getCustomer().getPhone() : null);

        Instant now = Instant.now();
        Reservation reservation = Reservation.builder()
                .confirmationCode(allocationHelper.generateUniqueConfirmationCode())
                .guestName(resolvedGuestName)
                .guestPhone(resolvedGuestPhone)
                .customer(entry.getCustomer())
                .createdByEmployee(staffActor)
                .table(allocatedTable)
                .partySize(entry.getPartySize())
                .reservationDate(effectiveDate)
                .startTime(effectiveTime)
                .endTime(endDT.toLocalTime())
                .startDateTime(startDT)
                .endDateTime(endDT)
                .status(request.isSeatImmediately() ? ReservationStatus.SEATED : ReservationStatus.CONFIRMED)
                .specialRequests(entry.getNotes())
                .checkedInAt(request.isSeatImmediately() ? now : null)
                .seatedAt(request.isSeatImmediately() ? now : null)
                .updatedByStaff(staffActor)
                .build();

        Reservation savedReservation = reservationRepository.save(reservation);

        allocatedTable.setStatus(request.isSeatImmediately() ? TableStatus.OCCUPIED : TableStatus.RESERVED);
        diningTableRepository.save(allocatedTable);

        entry.setAssignedTable(allocatedTable);
        entry.setAssignedReservation(savedReservation);
        entry.setStatus(request.isSeatImmediately() ? WaitlistStatus.SEATED : WaitlistStatus.NOTIFIED);
        if (request.isSeatImmediately()) {
            entry.setSeatedAt(now);
        }

        WaitlistEntry savedEntry = waitlistRepository.save(entry);
        if (entry.getCustomer() != null) {
            notificationService.notifyUser(
                    entry.getCustomer(),
                    NotificationType.WAITLIST_ASSIGNED,
                    "Table " + allocatedTable.getTableNumber() + " Assigned",
                    "Assigned Table " + allocatedTable.getTableNumber() + " (" + savedReservation.getConfirmationCode() + ").",
                    "WAITLIST",
                    savedEntry.getId()
            );
        }

        return DtoMapper.toWaitlistResponse(savedEntry, null);
    }

    @Override
    @Transactional
    public WaitlistEntryResponse updateStatus(Long waitlistId, WaitlistStatus status) {
        WaitlistEntry entry = waitlistRepository.findWithDetailsById(waitlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found"));

        entry.setStatus(status);
        if (status == WaitlistStatus.SEATED && entry.getSeatedAt() == null) {
            entry.setSeatedAt(Instant.now());
        }
        return mapWithQueuePosition(waitlistRepository.save(entry));
    }

    private WaitlistEntryResponse mapWithQueuePosition(WaitlistEntry entry) {
        Long position = entry.getStatus() == WaitlistStatus.WAITING
                ? waitlistRepository.countQueuePosition(entry.getRequestedDate(), WaitlistStatus.WAITING, entry.getCreatedAt())
                : null;
        return DtoMapper.toWaitlistResponse(entry, position);
    }
}
