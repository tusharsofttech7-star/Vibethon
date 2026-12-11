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
public class AdminReportResponse {

    private LocalDate startDate;
    private LocalDate endDate;
    private long totalBookings;
    private long confirmedCount;
    private long checkedInCount;
    private long seatedCount;
    private long completedCount;
    private long cancelledCount;
    private long noShowCount;
    private double cancellationRate;
    private double noShowRate;
    private double liveOccupancyRate;
    private long totalTables;
    private long availableTables;
    private long reservedTables;
    private long occupiedTables;
    private long cleaningTables;
    private long activeWaitlistCount;
    private long activeStaffCount;
    private List<DailyBookingStat> dailyBreakdown;
    private List<ZoneUtilizationStat> zoneUtilization;
    private List<PeakHourStat> peakHours;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyBookingStat {
        private LocalDate date;
        private long total;
        private long completed;
        private long cancelled;
        private long noShows;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ZoneUtilizationStat {
        private String zone;
        private long totalTables;
        private long busyTables;
        private long bookings;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PeakHourStat {
        private String hour;
        private long bookings;
    }
}
