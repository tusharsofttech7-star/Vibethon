package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private boolean read;
    private Instant readAt;
    private String referenceType;
    private Long referenceId;
    private Instant createdAt;
}
