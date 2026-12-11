package com.stark.vibeathon.controller;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.NotificationPageResponse;
import com.stark.vibeathon.dto.NotificationResponse;
import com.stark.vibeathon.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<NotificationPageResponse>> getNotifications(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getUserNotifications(currentUser.getUserId(), page, Math.min(size, 50)),
                "Notifications retrieved"
        ));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.markAsRead(id, currentUser.getUserId()),
                "Notification marked as read"
        ));
    }

    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllAsRead(
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        int updated = notificationService.markAllAsRead(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(
                Map.of("updatedCount", updated),
                "All notifications marked as read"
        ));
    }
}
