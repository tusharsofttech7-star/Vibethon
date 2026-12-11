package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.RestaurantSetting;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.exception.ConflictException;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
class TableAllocationHelper {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;
    private final SecureRandom random = new SecureRandom();

    void validateSlotRequest(LocalDate date, LocalTime startTime, int partySize, RestaurantSetting setting) {
        if (date.isBefore(LocalDate.now())) {
            throw new BadRequestException("Reservation date cannot be in the past");
        }
        if (partySize < 1 || partySize > setting.getMaxPartySize()) {
            throw new BadRequestException("Party size must be between 1 and " + setting.getMaxPartySize());
        }

        LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
        if (startDateTime.isBefore(LocalDateTime.now().minusMinutes(15))) {
            throw new BadRequestException("Reservation start time must be in the future");
        }

        LocalDateTime endDateTime = startDateTime.plusMinutes(setting.getDefaultDurationMinutes());
        LocalDateTime closingBoundary = LocalDateTime.of(date, setting.getCloseTime());
        if (startTime.isBefore(setting.getOpenTime()) || endDateTime.isAfter(closingBoundary)) {
            throw new BadRequestException(
                    "Selected time slot must fit within restaurant hours ("
                            + setting.getOpenTime() + " to " + setting.getCloseTime() + ")"
            );
        }
    }

    DiningTable lockAndAllocateTable(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            int partySize,
            Long preferredTableId,
            Long excludeReservationId,
            boolean requireAvailableStatusNow
    ) {
        if (preferredTableId != null) {
            DiningTable chosen = diningTableRepository.findActiveByIdForUpdate(preferredTableId)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected dining table was not found or is inactive"));

            if (chosen.getCapacity() < partySize) {
                throw new BadRequestException(
                        "Table " + chosen.getTableNumber() + " seats " + chosen.getCapacity()
                                + " guests and cannot accommodate a party of " + partySize
                );
            }
            if (!isTableFree(chosen, startDateTime, endDateTime, excludeReservationId, requireAvailableStatusNow)) {
                throw new ConflictException(
                        "Table " + chosen.getTableNumber() + " is already booked or unavailable for this slot"
                );
            }
            return chosen;
        }

        List<DiningTable> candidates = diningTableRepository.findSuitableTablesForUpdate(partySize);
        if (candidates.isEmpty()) {
            throw new BadRequestException("No active dining table can accommodate a party of " + partySize);
        }

        for (DiningTable candidate : candidates) {
            if (isTableFree(candidate, startDateTime, endDateTime, excludeReservationId, requireAvailableStatusNow)) {
                return candidate;
            }
        }

        throw new ConflictException(
                "No suitable tables are available for " + partySize + " guests right now. Add guest to the waitlist instead."
        );
    }

    boolean isTableFree(
            DiningTable table,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            Long excludeReservationId,
            boolean requireAvailableStatusNow
    ) {
        if (requireAvailableStatusNow && table.getStatus() != TableStatus.AVAILABLE) {
            return false;
        }
        if (DtoMapper.isImmediateSlotOccupied(table, startDateTime, endDateTime)) {
            return false;
        }

        if (excludeReservationId != null) {
            return !reservationRepository.existsOverlappingReservationExcludingId(
                    table.getId(),
                    excludeReservationId,
                    startDateTime,
                    endDateTime,
                    DtoMapper.ACTIVE_RESERVATION_STATUSES
            );
        }

        return !reservationRepository.existsOverlappingReservation(
                table.getId(),
                startDateTime,
                endDateTime,
                DtoMapper.ACTIVE_RESERVATION_STATUSES
        );
    }

    String generateUniqueConfirmationCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder sb = new StringBuilder("SF-");
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
            }
            String candidate = sb.toString();
            if (!reservationRepository.existsByConfirmationCode(candidate)) {
                return candidate;
            }
        }
        return "SF-" + System.currentTimeMillis() % 1_000_000L;
    }
}
