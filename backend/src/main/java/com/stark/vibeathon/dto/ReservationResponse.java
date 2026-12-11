package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.TableStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {

    private Long id;
    private String confirmationCode;
    private String guestName;
    private String guestPhone;
    private boolean walkIn;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private Long tableId;
    private String tableNumber;
    private String tableZone;
    private int tableCapacity;
    private TableStatus tableStatus;
    private int partySize;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private ReservationStatus status;
    private String specialRequests;
    private Instant checkedInAt;
    private Instant seatedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private Instant createdAt;
}
