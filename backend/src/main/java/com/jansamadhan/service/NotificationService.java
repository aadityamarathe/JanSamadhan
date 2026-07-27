package com.jansamadhan.service;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.response.NotificationResponseDTO;
import com.jansamadhan.enums.NotificationType;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NotificationService {
    void createNotification(UUID userId, NotificationType type, String title, String body, String referenceId);
    PagedResponse<NotificationResponseDTO> getUserNotifications(UUID userId, Pageable pageable);
    long getUnreadCount(UUID userId);
    void markAsRead(Long notificationId);
    void markAllAsRead(UUID userId);
}
