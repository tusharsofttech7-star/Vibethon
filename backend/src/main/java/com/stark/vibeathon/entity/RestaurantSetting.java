package com.stark.vibeathon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "restaurant_settings")
public class RestaurantSetting extends BaseEntity {

    @Column(name = "restaurant_name", nullable = false, length = 120)
    private String restaurantName;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    @Column(name = "default_duration_minutes", nullable = false)
    private int defaultDurationMinutes;

    @Column(name = "slot_interval_minutes", nullable = false)
    private int slotIntervalMinutes;

    @Column(name = "max_party_size", nullable = false)
    private int maxPartySize;

    @Builder.Default
    @Column(name = "auto_assign_enabled", nullable = false)
    private boolean autoAssignEnabled = true;
}
