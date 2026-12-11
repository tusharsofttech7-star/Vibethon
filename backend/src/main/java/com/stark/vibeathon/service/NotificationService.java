package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.NotificationPageResponse;
import com.stark.vibeathon.dto.NotificationResponse;
import com.stark.vibeathon.entity.NotificationType;
import com.stark.vibeathon.entity.User;

public interface NotificationService {

    void notifyUser(
            User recipient,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId
    );

    NotificationPageResponse getUserNotifications(Long userId, int page, int size);

    NotificationResponse markAsRead(Long notificationId, Long userId);

    int markAllAsRead(Long userId);
}
