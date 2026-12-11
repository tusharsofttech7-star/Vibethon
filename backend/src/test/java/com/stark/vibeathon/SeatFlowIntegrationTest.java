package com.stark.vibeathon;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stark.vibeathon.dto.AssignWaitlistTableRequest;
import com.stark.vibeathon.dto.CreateReservationRequest;
import com.stark.vibeathon.dto.CreateStaffRequest;
import com.stark.vibeathon.dto.JoinWaitlistRequest;
import com.stark.vibeathon.dto.LoginRequest;
import com.stark.vibeathon.dto.RefreshTokenRequest;
import com.stark.vibeathon.dto.UpdateReservationRequest;
import com.stark.vibeathon.dto.WalkInRequest;
import com.stark.vibeathon.entity.DiningTable;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.Role;
import com.stark.vibeathon.entity.TableStatus;
import com.stark.vibeathon.exception.ConflictException;
import com.stark.vibeathon.repository.DiningTableRepository;
import com.stark.vibeathon.repository.RefreshTokenRepository;
import com.stark.vibeathon.repository.ReservationRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.repository.WaitlistRepository;
import com.stark.vibeathon.service.ReservationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SeatFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private DiningTableRepository diningTableRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private WaitlistRepository waitlistRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    private final List<Long> createdReservationIds = new ArrayList<>();
    private final List<Long> createdWaitlistIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();

    @AfterEach
    void cleanupTestRecords() {
        for (Long waitlistId : createdWaitlistIds) {
            waitlistRepository.findById(waitlistId).ifPresent(waitlistRepository::delete);
        }
        createdWaitlistIds.clear();

        for (Long reservationId : createdReservationIds) {
            reservationRepository.findWithDetailsById(reservationId).ifPresent(r -> {
                DiningTable t = r.getTable();
                reservationRepository.delete(r);
                if (t.getStatus() != TableStatus.AVAILABLE) {
                    t.setStatus(TableStatus.AVAILABLE);
                    diningTableRepository.save(t);
                }
            });
        }
        createdReservationIds.clear();

        for (Long userId : createdUserIds) {
            refreshTokenRepository.findAll().stream()
                    .filter(rt -> rt.getUser().getId().equals(userId))
                    .forEach(refreshTokenRepository::delete);
            userRepository.findById(userId).ifPresent(userRepository::delete);
        }
        createdUserIds.clear();
    }

    @Test
    void employeeAuthRefreshRotationReuseDetectionAndRolePermissionsWork() throws Exception {
        // Customer role cannot sign into employee portal
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("customer@seatflow.com", "Customer@123"))))
                .andExpect(status().isForbidden());

        // Unauthenticated requests are rejected with 401
        mockMvc.perform(get("/api/staff/dashboard"))
                .andExpect(status().isUnauthorized());

        // Legacy admin account logs in and retains full Manager privileges
        String legacyAdminAccess = loginAndGetToken("admin@seatflow.com", "Admin@123").accessToken();
        mockMvc.perform(get("/api/admin/staff")
                        .header("Authorization", "Bearer " + legacyAdminAccess))
                .andExpect(status().isOk());

        // Manager creates a new Waiter account
        String managerAccess = loginAndGetToken("manager@restrodesk.com", "Manager@123").accessToken();
        String waiterEmail = "waiter-" + UUID.randomUUID().toString().substring(0, 8) + "@restrodesk.test";
        CreateStaffRequest newWaiter = new CreateStaffRequest("Sam Host", waiterEmail, "+1-555-8888", "Secret123!", Role.WAITER);

        MvcResult staffRes = mockMvc.perform(post("/api/admin/staff")
                        .header("Authorization", "Bearer " + managerAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newWaiter)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("WAITER"))
                .andReturn();
        createdUserIds.add(objectMapper.readTree(staffRes.getResponse().getContentAsString()).get("data").get("id").asLong());

        // Waiter logs in and receives access + refresh token
        TokenPair waiterTokens = loginAndGetToken(waiterEmail, "Secret123!");

        // Waiter cannot access Manager-only Staff Management endpoint
        mockMvc.perform(get("/api/admin/staff")
                        .header("Authorization", "Bearer " + waiterTokens.accessToken()))
                .andExpect(status().isForbidden());

        // Refresh rotation succeeds
        MvcResult refreshRes = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(waiterTokens.refreshToken()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn();

        String refresh2 = objectMapper.readTree(refreshRes.getResponse().getContentAsString())
                .get("data").get("refreshToken").asText();
        assertThat(refresh2).isNotEqualTo(waiterTokens.refreshToken());

        // Reuse of rotated token is blocked and invalidates the family
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(waiterTokens.refreshToken()))))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refresh2))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullEmployeeReservationWalkInSeatingAndWaitlistWorkflow() throws Exception {
        String waiterAccess = loginAndGetToken("waiter@restrodesk.com", "Waiter@123").accessToken();

        // Dashboard summary returns all 5 essential metrics
        mockMvc.perform(get("/api/staff/dashboard")
                        .header("Authorization", "Bearer " + waiterAccess))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalTables").isNumber())
                .andExpect(jsonPath("$.data.availableTables").isNumber())
                .andExpect(jsonPath("$.data.occupiedTables").isNumber())
                .andExpect(jsonPath("$.data.todaysReservations").isNumber())
                .andExpect(jsonPath("$.data.waitingGuests").isNumber())
                .andExpect(jsonPath("$.data.dailyBookings").isArray())
                .andExpect(jsonPath("$.data.hourlyLoad").isArray());

        LocalDate futureDate = LocalDate.now().plusDays(14);
        LocalTime slotTime = LocalTime.of(19, 0);

        // Waiter enters guest name & phone directly -> smart allocation selects smallest suitable table (cap 2)
        CreateReservationRequest createReq = new CreateReservationRequest(
                "Olivia Vance",
                "+1-555-7001",
                futureDate,
                slotTime,
                2,
                null,
                "Corner table"
        );
        MvcResult createRes = mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.guestName").value("Olivia Vance"))
                .andExpect(jsonPath("$.data.guestPhone").value("+1-555-7001"))
                .andExpect(jsonPath("$.data.tableCapacity").value(2))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("data");
        Long reservationId = createdNode.get("id").asLong();
        Long tableId = createdNode.get("tableId").asLong();
        createdReservationIds.add(reservationId);

        // Search by guest phone finds the created reservation
        mockMvc.perform(get("/api/staff/reservations")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .param("search", "555-7001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].guestName").value("Olivia Vance"));

        // Explicit overlapping booking on same table returns 409 Conflict
        CreateReservationRequest overlapReq = new CreateReservationRequest(
                "Overlap Guest", "+1-555-7002", futureDate, LocalTime.of(19, 30), 2, tableId, null
        );
        mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overlapReq)))
                .andExpect(status().isConflict());

        // Edit reservation
        UpdateReservationRequest updateReq = new UpdateReservationRequest(
                "Olivia Vance-Updated", "+1-555-7001", futureDate, LocalTime.of(18, 30), 2, tableId, "Updated"
        );
        mockMvc.perform(put("/api/reservations/" + reservationId)
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.guestName").value("Olivia Vance-Updated"));

        // Check in -> Seat -> Complete -> Mark Available
        mockMvc.perform(post("/api/staff/reservations/" + reservationId + "/check-in")
                        .header("Authorization", "Bearer " + waiterAccess))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CHECKED_IN"));

        mockMvc.perform(post("/api/staff/reservations/" + reservationId + "/seat")
                        .header("Authorization", "Bearer " + waiterAccess))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SEATED"))
                .andExpect(jsonPath("$.data.tableStatus").value("OCCUPIED"));

        mockMvc.perform(post("/api/staff/reservations/" + reservationId + "/complete")
                        .header("Authorization", "Bearer " + waiterAccess))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.tableStatus").value("CLEANING"));

        mockMvc.perform(patch("/api/staff/tables/" + tableId + "/status")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("AVAILABLE"));

        // Walk-in suggest + immediate seating -> complete -> clean
        mockMvc.perform(get("/api/staff/walk-in/suggest")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .param("partySize", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recommendedTable.capacity").value(2));

        MvcResult walkInRes = mockMvc.perform(post("/api/staff/walk-in")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WalkInRequest("WalkIn Guest", "+1-555-7099", 2, null, "Quick lunch"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.walkIn").value(true))
                .andExpect(jsonPath("$.data.status").value("SEATED"))
                .andExpect(jsonPath("$.data.tableStatus").value("OCCUPIED"))
                .andReturn();

        JsonNode walkInNode = objectMapper.readTree(walkInRes.getResponse().getContentAsString()).get("data");
        Long walkInId = walkInNode.get("id").asLong();
        Long walkInTableId = walkInNode.get("tableId").asLong();
        createdReservationIds.add(walkInId);

        mockMvc.perform(post("/api/staff/reservations/" + walkInId + "/complete")
                        .header("Authorization", "Bearer " + waiterAccess))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/staff/tables/" + walkInTableId + "/status")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk());

        // Waitlist add & assign
        JoinWaitlistRequest wlReq = new JoinWaitlistRequest("Wait Guest", "+1-555-7088", futureDate.plusDays(1), LocalTime.of(20, 0), 2, "Window", "Prefers booth");
        MvcResult wlRes = mockMvc.perform(post("/api/waitlist")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wlReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.guestName").value("Wait Guest"))
                .andReturn();

        Long wlId = objectMapper.readTree(wlRes.getResponse().getContentAsString()).get("data").get("id").asLong();
        createdWaitlistIds.add(wlId);

        MvcResult assignRes = mockMvc.perform(post("/api/staff/waitlist/" + wlId + "/assign")
                        .header("Authorization", "Bearer " + waiterAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignWaitlistTableRequest(tableId, false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("NOTIFIED"))
                .andExpect(jsonPath("$.data.assignedTableId").value(tableId))
                .andReturn();

        createdReservationIds.add(objectMapper.readTree(assignRes.getResponse().getContentAsString())
                .get("data").get("assignedReservationId").asLong());
    }

    @Test
    void concurrentBookingsForSameTableAllowOnlyOneWinner() throws Exception {
        Long waiterId = userRepository.findByEmailIgnoreCase("waiter@restrodesk.com").orElseThrow().getId();
        DiningTable table = diningTableRepository.findByActiveTrueOrderByCapacityAscTableNumberAsc().getFirst();
        LocalDate targetDate = LocalDate.now().plusDays(21);
        LocalTime targetTime = LocalTime.of(18, 0);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<String>> results = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            results.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    var res = reservationService.createReservation(
                            waiterId,
                            new CreateReservationRequest("Concurrent " + idx, "+1-555-000" + idx, targetDate, targetTime, 2, table.getId(), null)
                    );
                    synchronized (createdReservationIds) {
                        createdReservationIds.add(res.getId());
                    }
                    return "CREATED";
                } catch (ConflictException ex) {
                    return "CONFLICT";
                }
            }));
        }

        ready.await();
        start.countDown();

        List<String> outcomes = new ArrayList<>();
        for (Future<String> future : results) {
            outcomes.add(future.get());
        }
        pool.shutdown();

        assertThat(outcomes).containsExactlyInAnyOrder("CREATED", "CONFLICT");
        assertThat(reservationRepository.findOverlappingActiveReservations(
                targetDate.atTime(targetTime),
                targetDate.atTime(targetTime.plusMinutes(90)),
                List.of(ReservationStatus.CONFIRMED)
        ).stream().filter(r -> r.getTable().getId().equals(table.getId())).count()).isEqualTo(1L);
    }

    private TokenPair loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
        return new TokenPair(data.get("accessToken").asText(), data.get("refreshToken").asText());
    }

    private record TokenPair(String accessToken, String refreshToken) {
    }
}
