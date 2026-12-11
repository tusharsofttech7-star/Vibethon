package com.stark.vibeathon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantSettingResponse {

    private Long id;
    private String restaurantName;
    private LocalTime openTime;
    private LocalTime closeTime;
    private int defaultDurationMinutes;
    private int slotIntervalMinutes;
    private int maxPartySize;
    private boolean autoAssignEnabled;
}
