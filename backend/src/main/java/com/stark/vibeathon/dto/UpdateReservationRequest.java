package com.stark.vibeathon.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReservationRequest {

    @NotBlank(message = "Guest name is required")
    @Size(max = 120, message = "Guest name must not exceed 120 characters")
    private String guestName;

    @Size(max = 30, message = "Guest phone must not exceed 30 characters")
    private String guestPhone;

    @NotNull(message = "Reservation date is required")
    private LocalDate reservationDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "Party size is required")
    @Min(value = 1, message = "Party size must be at least 1")
    @Max(value = 30, message = "Party size must not exceed 30")
    private Integer partySize;

    private Long tableId;

    @Size(max = 500, message = "Special requests must not exceed 500 characters")
    private String specialRequests;
}
