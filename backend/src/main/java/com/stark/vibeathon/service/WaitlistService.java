package com.stark.vibeathon.service;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.AssignWaitlistTableRequest;
import com.stark.vibeathon.dto.JoinWaitlistRequest;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.WaitlistEntryResponse;
import com.stark.vibeathon.entity.WaitlistStatus;

import java.time.LocalDate;

public interface WaitlistService {

    WaitlistEntryResponse joinWaitlist(Long employeeId, JoinWaitlistRequest request);

    WaitlistEntryResponse cancelWaitlistEntry(Long waitlistId, AuthenticatedUser currentUser);

    PagedResponse<WaitlistEntryResponse> getStaffWaitlist(
            WaitlistStatus status,
            LocalDate date,
            int page,
            int size
    );

    WaitlistEntryResponse assignTable(Long waitlistId, Long staffUserId, AssignWaitlistTableRequest request);

    WaitlistEntryResponse updateStatus(Long waitlistId, WaitlistStatus status);
}
