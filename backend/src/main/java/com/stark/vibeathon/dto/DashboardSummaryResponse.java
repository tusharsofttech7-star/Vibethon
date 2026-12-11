package com.stark.vibeathon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {

    private long totalTables;
    private long availableTables;
    private long occupiedTables;
    private long reservedTables;
    private long cleaningTables;
    private long todaysReservations;
    private long waitingGuests;
    private List<ReservationResponse> todaysSchedule;
    private List<DailyVolumePoint> dailyBookings;
    private List<HourlyVolumePoint> hourlyLoad;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyVolumePoint {
        private LocalDate date;
        private long total;
        private long completed;
        private long active;
        private long cancelledOrNoShow;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HourlyVolumePoint {
        private String hour;
        private long bookings;
    }
}
