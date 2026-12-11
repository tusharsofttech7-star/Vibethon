package com.stark.vibeathon.controller;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.AssignWaitlistTableRequest;
import com.stark.vibeathon.dto.AvailabilityResponse;
import com.stark.vibeathon.dto.DashboardSummaryResponse;
import com.stark.vibeathon.dto.DiningTableResponse;
import com.stark.vibeathon.dto.DiningTableStatusRequest;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.ReservationResponse;
import com.stark.vibeathon.dto.UpdateWaitlistStatusRequest;
import com.stark.vibeathon.dto.WaitlistEntryResponse;
import com.stark.vibeathon.dto.WalkInRequest;
import com.stark.vibeathon.entity.ReservationStatus;
import com.stark.vibeathon.entity.WaitlistStatus;
import com.stark.vibeathon.service.ReservationService;
import com.stark.vibeathon.service.TableService;
import com.stark.vibeathon.service.WaitlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final ReservationService reservationService;
    private final TableService tableService;
    private final WaitlistService waitlistService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getDashboardSummary() {
        return ResponseEntity.ok(ApiResponse.ok(
                reservationService.getDashboardSummary(),
                "Dashboard summary retrieved"
        ));
    }

    @GetMapping("/walk-in/suggest")
    public ResponseEntity<ApiResponse<AvailabilityResponse>> suggestWalkInTable(
            @RequestParam(defaultValue = "2") int partySize
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                tableService.suggestWalkInAvailability(partySize),
                "Walk-in table suggestion retrieved"
        ));
    }

    @PostMapping("/walk-in")
    public ResponseEntity<ApiResponse<ReservationResponse>> seatWalkIn(
            @AuthenticationPrincipal AuthenticatedUser staffUser,
            @Valid @RequestBody WalkInRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                reservationService.createWalkIn(staffUser.getUserId(), request),
                "Walk-in guest seated"
        ));
    }

    @GetMapping("/reservations")
    public ResponseEntity<ApiResponse<PagedResponse<ReservationResponse>>> listReservations(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                reservationService.getStaffReservations(date, status, search, page, Math.min(size, 50)),
                "Staff reservations retrieved"
        ));
    }

    @PostMapping("/reservations/{id}/check-in")
    public ResponseEntity<ApiResponse<ReservationResponse>> checkInReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser staffUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                reservationService.checkInReservation(id, staffUser.getUserId()),
                "Guest checked in"
        ));
    }

    @PostMapping("/reservations/{id}/seat")
    public ResponseEntity<ApiResponse<ReservationResponse>> seatReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser staffUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                reservationService.seatReservation(id, staffUser.getUserId()),
                "Guest seated at table"
        ));
    }

    @PostMapping("/reservations/{id}/complete")
    public ResponseEntity<ApiResponse<ReservationResponse>> completeReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser staffUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                reservationService.completeReservation(id, staffUser.getUserId()),
                "Dining session completed; table marked for cleaning"
        ));
    }

    @PostMapping("/reservations/{id}/no-show")
    public ResponseEntity<ApiResponse<ReservationResponse>> markNoShow(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser staffUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                reservationService.markNoShow(id, staffUser.getUserId()),
                "Reservation marked as no-show"
        ));
    }

    @PatchMapping("/tables/{tableId}/status")
    public ResponseEntity<ApiResponse<DiningTableResponse>> updateTableStatus(
            @PathVariable Long tableId,
            @Valid @RequestBody DiningTableStatusRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                tableService.updateTableStatus(tableId, request.getStatus()),
                "Table status updated"
        ));
    }

    @GetMapping("/waitlist")
    public ResponseEntity<ApiResponse<PagedResponse<WaitlistEntryResponse>>> listWaitlist(
            @RequestParam(required = false) WaitlistStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                waitlistService.getStaffWaitlist(status, date, page, Math.min(size, 50)),
                "Waitlist queue retrieved"
        ));
    }

    @PostMapping("/waitlist/{id}/assign")
    public ResponseEntity<ApiResponse<WaitlistEntryResponse>> assignWaitlistTable(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser staffUser,
            @RequestBody(required = false) AssignWaitlistTableRequest request
    ) {
        AssignWaitlistTableRequest effectiveRequest = request != null ? request : new AssignWaitlistTableRequest();
        return ResponseEntity.ok(ApiResponse.ok(
                waitlistService.assignTable(id, staffUser.getUserId(), effectiveRequest),
                "Table assigned to waitlist guest"
        ));
    }

    @PatchMapping("/waitlist/{id}/status")
    public ResponseEntity<ApiResponse<WaitlistEntryResponse>> updateWaitlistStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWaitlistStatusRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                waitlistService.updateStatus(id, request.getStatus()),
                "Waitlist status updated"
        ));
    }
}
