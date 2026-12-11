package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.AdminReportResponse;
import com.stark.vibeathon.dto.AdminReportResponse.DailyBookingStat;
import com.stark.vibeathon.dto.AdminReportResponse.PeakHourStat;
import com.stark.vibeathon.dto.AdminReportResponse.ZoneUtilizationStat;
import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.Role;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.entity.WaitlistStatus;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.repository.WaitlistRepository;
import com.stark.vibeathon.service.AdminReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class AdminReportServiceImpl implements AdminReportService {

    private final ReservationRepository reservationRepository;
    private final DiningTableRepository diningTableRepository;
    private final WaitlistRepository waitlistRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminReportResponse getReportSummary(LocalDate startDate, LocalDate endDate) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now().plusDays(1);
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(6);

        if (effectiveEnd.isBefore(effectiveStart)) {
            throw new BadRequestException("Report end date must not precede start date");
        }

        List<Reservation> reservations = reservationRepository
                .findByReservationDateBetweenOrderByReservationDateAscStartTimeAsc(effectiveStart, effectiveEnd);
        List<DiningTable> activeTables = diningTableRepository.findByActiveTrueOrderByCapacityAscTableNumberAsc();

        long totalBookings = reservations.size();
        long confirmed = countByStatus(reservations, ReservationStatus.CONFIRMED);
        long checkedIn = countByStatus(reservations, ReservationStatus.CHECKED_IN);
        long seated = countByStatus(reservations, ReservationStatus.SEATED);
        long completed = countByStatus(reservations, ReservationStatus.COMPLETED);
        long cancelled = countByStatus(reservations, ReservationStatus.CANCELLED);
        long noShows = countByStatus(reservations, ReservationStatus.NO_SHOW);

        double cancellationRate = totalBookings > 0 ? roundPercent(cancelled * 100.0 / totalBookings) : 0.0;
        double noShowRate = totalBookings > 0 ? roundPercent(noShows * 100.0 / totalBookings) : 0.0;

        long totalTables = activeTables.size();
        long availableTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.AVAILABLE).count();
        long reservedTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.RESERVED).count();
        long occupiedTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.OCCUPIED).count();
        long cleaningTables = activeTables.stream().filter(t -> t.getStatus() == TableStatus.CLEANING).count();

        double liveOccupancyRate = totalTables > 0
                ? roundPercent((occupiedTables + reservedTables) * 100.0 / totalTables)
                : 0.0;

        long activeWaitlistCount = waitlistRepository.countByStatus(WaitlistStatus.WAITING)
                + waitlistRepository.countByStatus(WaitlistStatus.NOTIFIED);
        long activeStaffCount = userRepository.countByRoleAndActiveTrue(Role.STAFF)
                + userRepository.countByRoleAndActiveTrue(Role.ADMIN);

        List<DailyBookingStat> dailyBreakdown = buildDailyBreakdown(effectiveStart, effectiveEnd, reservations);
        List<ZoneUtilizationStat> zoneUtilization = buildZoneUtilization(activeTables, reservations);
        List<PeakHourStat> peakHours = buildPeakHours(reservations);

        return AdminReportResponse.builder()
                .startDate(effectiveStart)
                .endDate(effectiveEnd)
                .totalBookings(totalBookings)
                .confirmedCount(confirmed)
                .checkedInCount(checkedIn)
                .seatedCount(seated)
                .completedCount(completed)
                .cancelledCount(cancelled)
                .noShowCount(noShows)
                .cancellationRate(cancellationRate)
                .noShowRate(noShowRate)
                .liveOccupancyRate(liveOccupancyRate)
                .totalTables(totalTables)
                .availableTables(availableTables)
                .reservedTables(reservedTables)
                .occupiedTables(occupiedTables)
                .cleaningTables(cleaningTables)
                .activeWaitlistCount(activeWaitlistCount)
                .activeStaffCount(activeStaffCount)
                .dailyBreakdown(dailyBreakdown)
                .zoneUtilization(zoneUtilization)
                .peakHours(peakHours)
                .build();
    }

    private long countByStatus(List<Reservation> reservations, ReservationStatus status) {
        return reservations.stream().filter(r -> r.getStatus() == status).count();
    }

    private double roundPercent(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private List<DailyBookingStat> buildDailyBreakdown(
            LocalDate startDate,
            LocalDate endDate,
            List<Reservation> reservations
    ) {
        Map<LocalDate, List<Reservation>> grouped = new LinkedHashMap<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            grouped.put(cursor, new ArrayList<>());
            cursor = cursor.plusDays(1);
        }
        for (Reservation reservation : reservations) {
            grouped.computeIfPresent(reservation.getReservationDate(), (k, list) -> {
                list.add(reservation);
                return list;
            });
        }

        List<DailyBookingStat> stats = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Reservation>> entry : grouped.entrySet()) {
            List<Reservation> dayList = entry.getValue();
            stats.add(DailyBookingStat.builder()
                    .date(entry.getKey())
                    .total(dayList.size())
                    .completed(countByStatus(dayList, ReservationStatus.COMPLETED))
                    .cancelled(countByStatus(dayList, ReservationStatus.CANCELLED))
                    .noShows(countByStatus(dayList, ReservationStatus.NO_SHOW))
                    .build());
        }
        return stats;
    }

    private List<ZoneUtilizationStat> buildZoneUtilization(
            List<DiningTable> tables,
            List<Reservation> reservations
    ) {
        Map<String, List<DiningTable>> tablesByZone = new LinkedHashMap<>();
        for (DiningTable table : tables) {
            tablesByZone.computeIfAbsent(table.getZone(), k -> new ArrayList<>()).add(table);
        }

        Map<String, Long> bookingsByZone = new LinkedHashMap<>();
        for (Reservation reservation : reservations) {
            String zone = reservation.getTable().getZone();
            bookingsByZone.merge(zone, 1L, Long::sum);
        }

        List<ZoneUtilizationStat> result = new ArrayList<>();
        for (Map.Entry<String, List<DiningTable>> entry : tablesByZone.entrySet()) {
            String zone = entry.getKey();
            List<DiningTable> zoneTables = entry.getValue();
            long busy = zoneTables.stream()
                    .filter(t -> t.getStatus() == TableStatus.OCCUPIED || t.getStatus() == TableStatus.RESERVED)
                    .count();
            result.add(ZoneUtilizationStat.builder()
                    .zone(zone)
                    .totalTables(zoneTables.size())
                    .busyTables(busy)
                    .bookings(bookingsByZone.getOrDefault(zone, 0L))
                    .build());
        }
        return result;
    }

    private List<PeakHourStat> buildPeakHours(List<Reservation> reservations) {
        Map<Integer, Long> hourCounts = new TreeMap<>();
        for (Reservation reservation : reservations) {
            int hour = reservation.getStartTime().getHour();
            hourCounts.merge(hour, 1L, Long::sum);
        }
        return hourCounts.entrySet().stream()
                .map(entry -> PeakHourStat.builder()
                        .hour(String.format("%02d:00", entry.getKey()))
                        .bookings(entry.getValue())
                        .build())
                .toList();
    }
}
