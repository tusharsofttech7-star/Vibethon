package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.WaitlistStatus;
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
public class WaitlistEntryResponse {

    private Long id;
    private String guestName;
    private String guestPhone;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private LocalDate requestedDate;
    private LocalTime requestedTime;
    private int partySize;
    private String preferredZone;
    private String notes;
    private WaitlistStatus status;
    private Long queuePosition;
    private Long assignedTableId;
    private String assignedTableNumber;
    private Long assignedReservationId;
    private Instant seatedAt;
    private Instant createdAt;
}
