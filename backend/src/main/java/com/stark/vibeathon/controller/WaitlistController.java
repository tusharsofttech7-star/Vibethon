package com.stark.vibeathon.controller;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.JoinWaitlistRequest;
import com.stark.vibeathon.dto.WaitlistEntryResponse;
import com.stark.vibeathon.service.WaitlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/waitlist")
@RequiredArgsConstructor
public class WaitlistController {

    private final WaitlistService waitlistService;

    @PostMapping
    public ResponseEntity<ApiResponse<WaitlistEntryResponse>> joinWaitlist(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody JoinWaitlistRequest request
    ) {
        WaitlistEntryResponse response = waitlistService.joinWaitlist(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Added to waitlist successfully"));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<WaitlistEntryResponse>> cancelWaitlistEntry(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                waitlistService.cancelWaitlistEntry(id, currentUser),
                "Waitlist entry cancelled"
        ));
    }
}
