package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.NotificationPageResponse;
import com.stark.vibeathon.dto.NotificationResponse;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.entity.Notification;
import com.stark.vibeathon.entity.NotificationType;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.repository.NotificationRepository;
import com.stark.vibeathon.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void notifyUser(
            User recipient,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId
    ) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .title(title)
                .message(message)
                .read(false)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .build();
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPageResponse getUserNotifications(Long userId, int page, int size) {
        Page<Notification> notificationPage = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(
                userId,
                PageRequest.of(page, size)
        );
        long unreadCount = notificationRepository.countByRecipientIdAndReadFalse(userId);

        return NotificationPageResponse.builder()
                .notifications(PagedResponse.from(notificationPage, DtoMapper::toNotificationResponse))
                .unreadCount(unreadCount)
                .build();
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
        }
        return DtoMapper.toNotificationResponse(notification);
    }

    @Override
    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsRead(userId, Instant.now());
    }
}
