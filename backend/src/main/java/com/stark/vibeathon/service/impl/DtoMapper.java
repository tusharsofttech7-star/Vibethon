package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.DiningTableResponse;
import com.stark.vibeathon.dto.NotificationResponse;
import com.stark.vibeathon.dto.ReservationResponse;
import com.stark.vibeathon.dto.RestaurantSettingResponse;
import com.stark.vibeathon.dto.UserResponse;
import com.stark.vibeathon.dto.WaitlistEntryResponse;
import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.Notification;
import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.RestaurantSetting;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.entity.WaitlistEntry;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

final class DtoMapper {

    static final Set<ReservationStatus> ACTIVE_RESERVATION_STATUSES = EnumSet.of(
            ReservationStatus.CONFIRMED,
            ReservationStatus.CHECKED_IN,
            ReservationStatus.SEATED
    );

    private DtoMapper() {
    }

    static UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    static DiningTableResponse toTableResponse(DiningTable table, Boolean availableForSlot, Boolean recommended) {
        return DiningTableResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .capacity(table.getCapacity())
                .zone(table.getZone())
                .posX(table.getPosX())
                .posY(table.getPosY())
                .shape(table.getShape())
                .status(table.getStatus())
                .active(table.isActive())
                .availableForSlot(availableForSlot)
                .recommended(recommended)
                .build();
    }

    static ReservationResponse toReservationResponse(Reservation reservation) {
        User customer = reservation.getCustomer();
        String guestName = reservation.getGuestName() != null
                ? reservation.getGuestName()
                : (customer != null ? customer.getFullName() : "Guest");
        String guestPhone = reservation.getGuestPhone() != null
                ? reservation.getGuestPhone()
                : (customer != null ? customer.getPhone() : null);

        return ReservationResponse.builder()
                .id(reservation.getId())
                .confirmationCode(reservation.getConfirmationCode())
                .guestName(guestName)
                .guestPhone(guestPhone)
                .walkIn(reservation.isWalkIn())
                .customerId(customer != null ? customer.getId() : null)
                .customerName(guestName)
                .customerEmail(customer != null ? customer.getEmail() : null)
                .customerPhone(guestPhone)
                .tableId(reservation.getTable().getId())
                .tableNumber(reservation.getTable().getTableNumber())
                .tableZone(reservation.getTable().getZone())
                .tableCapacity(reservation.getTable().getCapacity())
                .tableStatus(reservation.getTable().getStatus())
                .partySize(reservation.getPartySize())
                .reservationDate(reservation.getReservationDate())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .status(reservation.getStatus())
                .specialRequests(reservation.getSpecialRequests())
                .checkedInAt(reservation.getCheckedInAt())
                .seatedAt(reservation.getSeatedAt())
                .completedAt(reservation.getCompletedAt())
                .cancelledAt(reservation.getCancelledAt())
                .createdAt(reservation.getCreatedAt())
                .build();
    }

    static WaitlistEntryResponse toWaitlistResponse(WaitlistEntry entry, Long queuePosition) {
        User customer = entry.getCustomer();
        String guestName = entry.getGuestName() != null
                ? entry.getGuestName()
                : (customer != null ? customer.getFullName() : "Guest");
        String guestPhone = entry.getGuestPhone() != null
                ? entry.getGuestPhone()
                : (customer != null ? customer.getPhone() : null);

        return WaitlistEntryResponse.builder()
                .id(entry.getId())
                .guestName(guestName)
                .guestPhone(guestPhone)
                .customerId(customer != null ? customer.getId() : null)
                .customerName(guestName)
                .customerEmail(customer != null ? customer.getEmail() : null)
                .customerPhone(guestPhone)
                .requestedDate(entry.getRequestedDate())
                .requestedTime(entry.getRequestedTime())
                .partySize(entry.getPartySize())
                .preferredZone(entry.getPreferredZone())
                .notes(entry.getNotes())
                .status(entry.getStatus())
                .queuePosition(queuePosition)
                .assignedTableId(entry.getAssignedTable() != null ? entry.getAssignedTable().getId() : null)
                .assignedTableNumber(entry.getAssignedTable() != null ? entry.getAssignedTable().getTableNumber() : null)
                .assignedReservationId(entry.getAssignedReservation() != null ? entry.getAssignedReservation().getId() : null)
                .seatedAt(entry.getSeatedAt())
                .createdAt(entry.getCreatedAt())
                .build();
    }

    static NotificationResponse toNotificationResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .read(notification.isRead())
                .readAt(notification.getReadAt())
                .referenceType(notification.getReferenceType())
                .referenceId(notification.getReferenceId())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    static RestaurantSettingResponse toSettingResponse(RestaurantSetting setting) {
        return RestaurantSettingResponse.builder()
                .id(setting.getId())
                .restaurantName(setting.getRestaurantName())
                .openTime(setting.getOpenTime())
                .closeTime(setting.getCloseTime())
                .defaultDurationMinutes(setting.getDefaultDurationMinutes())
                .slotIntervalMinutes(setting.getSlotIntervalMinutes())
                .maxPartySize(setting.getMaxPartySize())
                .autoAssignEnabled(setting.isAutoAssignEnabled())
                .build();
    }

    static boolean isImmediateSlotOccupied(DiningTable table, LocalDateTime startDT, LocalDateTime endDT) {
        LocalDateTime now = LocalDateTime.now();
        boolean overlapsNow = !startDT.isAfter(now.plusMinutes(30)) && !endDT.isBefore(now.minusMinutes(15));
        if (!overlapsNow) {
            return false;
        }
        return table.getStatus() == TableStatus.OCCUPIED || table.getStatus() == TableStatus.CLEANING;
    }
}
