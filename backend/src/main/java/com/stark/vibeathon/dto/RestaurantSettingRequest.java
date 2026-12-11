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

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantSettingRequest {

    @NotBlank(message = "Restaurant name is required")
    @Size(max = 120)
    private String restaurantName;

    @NotNull(message = "Opening time is required")
    private LocalTime openTime;

    @NotNull(message = "Closing time is required")
    private LocalTime closeTime;

    @NotNull(message = "Default duration is required")
    @Min(30)
    @Max(360)
    private Integer defaultDurationMinutes;

    @NotNull(message = "Slot interval is required")
    @Min(15)
    @Max(120)
    private Integer slotIntervalMinutes;

    @NotNull(message = "Max party size is required")
    @Min(1)
    @Max(40)
    private Integer maxPartySize;

    @NotNull(message = "Auto-assign setting is required")
    private Boolean autoAssignEnabled;
}
