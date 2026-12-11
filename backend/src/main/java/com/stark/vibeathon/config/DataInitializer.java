package com.stark.vibeathon.config;

import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.Reservation;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.Role;
import com.stark.vibeathon.entity.TableShape;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.entity.WaitlistEntry;
import com.stark.vibeathon.entity.WaitlistStatus;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.repository.WaitlistRepository;
import com.stark.vibeathon.service.RestaurantSettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;
    private final WaitlistRepository waitlistRepository;
    private final RestaurantSettingService restaurantSettingService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        ensureSchemaCompatibility();
        restaurantSettingService.getSettingsEntity();

        User manager = ensureUser("Maya Lin", "manager@restrodesk.com", "+1-555-0101", "Manager@123", Role.MANAGER);
        User waiter = ensureUser("Jordan Reyes", "waiter@restrodesk.com", "+1-555-0102", "Waiter@123", Role.WAITER);

        List<DiningTable> tables = ensureTables();
        ensureSampleActivity(manager, waiter, tables);
    }

    private void ensureSchemaCompatibility() {
        jdbcTemplate.execute("ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check");
        jdbcTemplate.execute(
                "ALTER TABLE users ADD CONSTRAINT users_role_check "
                        + "CHECK (role IN ('MANAGER', 'WAITER', 'ADMIN', 'STAFF', 'CUSTOMER'))"
        );
        jdbcTemplate.execute("ALTER TABLE reservations ALTER COLUMN customer_id DROP NOT NULL");
        jdbcTemplate.execute("ALTER TABLE waitlist_entries ALTER COLUMN customer_id DROP NOT NULL");
        jdbcTemplate.execute(
                "UPDATE reservations r SET guest_name = u.full_name, guest_phone = u.phone "
                        + "FROM users u WHERE r.customer_id = u.id AND r.guest_name IS NULL"
        );
        jdbcTemplate.execute(
                "UPDATE waitlist_entries w SET guest_name = u.full_name, guest_phone = u.phone "
                        + "FROM users u WHERE w.customer_id = u.id AND w.guest_name IS NULL"
        );
        jdbcTemplate.execute("UPDATE reservations SET is_walk_in = false WHERE is_walk_in IS NULL");
        jdbcTemplate.execute("UPDATE restaurant_settings SET restaurant_name = 'RestroDesk Bistro' WHERE restaurant_name = 'SeatFlow Bistro'");
    }

    private User ensureUser(String fullName, String email, String phone, String rawPassword, Role role) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .fullName(fullName)
                                .email(email.toLowerCase())
                                .phone(phone)
                                .passwordHash(passwordEncoder.encode(rawPassword))
                                .role(role)
                                .active(true)
                                .build()
                ));
    }

    private List<DiningTable> ensureTables() {
        if (diningTableRepository.count() > 0) {
            return diningTableRepository.findByActiveTrueOrderByCapacityAscTableNumberAsc();
        }

        List<DiningTable> initialTables = List.of(
                DiningTable.builder().tableNumber("T1").capacity(2).zone("Window").posX(1).posY(1).shape(TableShape.ROUND).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T2").capacity(2).zone("Window").posX(2).posY(1).shape(TableShape.ROUND).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T3").capacity(4).zone("Main Hall").posX(1).posY(2).shape(TableShape.SQUARE).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T4").capacity(4).zone("Main Hall").posX(2).posY(2).shape(TableShape.SQUARE).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T5").capacity(6).zone("Main Hall").posX(3).posY(2).shape(TableShape.RECTANGLE).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T6").capacity(4).zone("Patio").posX(1).posY(3).shape(TableShape.ROUND).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T7").capacity(6).zone("Patio").posX(2).posY(3).shape(TableShape.RECTANGLE).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T8").capacity(8).zone("Private Lounge").posX(3).posY(1).shape(TableShape.RECTANGLE).status(TableStatus.AVAILABLE).active(true).build(),
                DiningTable.builder().tableNumber("T9").capacity(10).zone("Private Lounge").posX(3).posY(3).shape(TableShape.RECTANGLE).status(TableStatus.AVAILABLE).active(true).build()
        );
        List<DiningTable> saved = diningTableRepository.saveAll(initialTables);
        log.info("Seeded {} initial RestroDesk dining tables.", saved.size());
        return saved;
    }

    private void ensureSampleActivity(User manager, User waiter, List<DiningTable> tables) {
        if (reservationRepository.count() > 0 || tables.size() < 7) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate yesterday = today.minusDays(1);

        DiningTable t1 = findByNumber(tables, "T1");
        DiningTable t3 = findByNumber(tables, "T3");
        DiningTable t5 = findByNumber(tables, "T5");
        DiningTable t7 = findByNumber(tables, "T7");

        reservationRepository.saveAll(List.of(
                buildSeedReservation("SF-DEMO01", "Emma Carter", "+1-555-0141", t1, 2, yesterday, LocalTime.of(18, 30), ReservationStatus.COMPLETED, "Window booth", waiter),
                buildSeedReservation("SF-DEMO05", "Liam Johnson", "+1-555-0142", t3, 4, tomorrow, LocalTime.of(19, 0), ReservationStatus.CONFIRMED, "Anniversary dessert", manager),
                buildSeedReservation("SF-DEMO06", "Sophia Chen", "+1-555-0143", t5, 5, tomorrow, LocalTime.of(20, 0), ReservationStatus.CONFIRMED, "High chair needed", waiter),
                buildSeedReservation("SF-DEMO07", "Noah Patel", "+1-555-0144", t7, 6, today, LocalTime.of(20, 30), ReservationStatus.CONFIRMED, "Quiet corner", waiter)
        ));

        if (waitlistRepository.count() == 0) {
            waitlistRepository.save(WaitlistEntry.builder()
                    .guestName("Alex Rivera")
                    .guestPhone("+1-555-0145")
                    .createdByEmployee(waiter)
                    .requestedDate(today)
                    .requestedTime(LocalTime.of(19, 30))
                    .partySize(4)
                    .preferredZone("Main Hall")
                    .notes("Flexible on seating zone")
                    .status(WaitlistStatus.WAITING)
                    .build());
        }
    }

    private DiningTable findByNumber(List<DiningTable> tables, String number) {
        return tables.stream()
                .filter(t -> t.getTableNumber().equalsIgnoreCase(number))
                .findFirst()
                .orElse(tables.getFirst());
    }

    private Reservation buildSeedReservation(
            String code,
            String guestName,
            String guestPhone,
            DiningTable table,
            int partySize,
            LocalDate date,
            LocalTime startTime,
            ReservationStatus status,
            String specialRequests,
            User employee
    ) {
        LocalDateTime startDT = LocalDateTime.of(date, startTime);
        LocalDateTime endDT = startDT.plusMinutes(90);
        Instant now = Instant.now();

        return Reservation.builder()
                .confirmationCode(code)
                .guestName(guestName)
                .guestPhone(guestPhone)
                .walkIn(false)
                .createdByEmployee(employee)
                .updatedByStaff(employee)
                .table(table)
                .partySize(partySize)
                .reservationDate(date)
                .startTime(startTime)
                .endTime(endDT.toLocalTime())
                .startDateTime(startDT)
                .endDateTime(endDT)
                .status(status)
                .specialRequests(specialRequests)
                .checkedInAt(status == ReservationStatus.COMPLETED ? now : null)
                .seatedAt(status == ReservationStatus.COMPLETED ? now : null)
                .completedAt(status == ReservationStatus.COMPLETED ? now : null)
                .build();
    }
}
