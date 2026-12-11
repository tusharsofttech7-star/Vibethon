package com.stark.vibeathon.service;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.CreateReservationRequest;
import com.stark.vibeathon.dto.DashboardSummaryResponse;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.ReservationResponse;
import com.stark.vibeathon.dto.UpdateReservationRequest;
import com.stark.vibeathon.dto.WalkInRequest;
import com.stark.vibeathon.entity.ReservationStatus;

import java.time.LocalDate;

public interface ReservationService {

    DashboardSummaryResponse getDashboardSummary();

    ReservationResponse createReservation(Long employeeId, CreateReservationRequest request);

    ReservationResponse createWalkIn(Long employeeId, WalkInRequest request);

    ReservationResponse getReservationById(Long reservationId, AuthenticatedUser currentUser);

    ReservationResponse updateReservation(
            Long reservationId,
            AuthenticatedUser currentUser,
            UpdateReservationRequest request
    );

    ReservationResponse cancelReservation(Long reservationId, AuthenticatedUser currentUser);

    PagedResponse<ReservationResponse> getStaffReservations(
            LocalDate date,
            ReservationStatus status,
            String search,
            int page,
            int size
    );

    ReservationResponse checkInReservation(Long reservationId, Long staffUserId);

    ReservationResponse seatReservation(Long reservationId, Long staffUserId);

    ReservationResponse completeReservation(Long reservationId, Long staffUserId);

    ReservationResponse markNoShow(Long reservationId, Long staffUserId);
}
