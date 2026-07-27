package com.jansamadhan.service.impl;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.mapper.NotificationMapper;
import com.jansamadhan.dto.response.NotificationResponseDTO;
import com.jansamadhan.entity.Notification;
import com.jansamadhan.entity.User;
import com.jansamadhan.enums.NotificationType;
import com.jansamadhan.repository.NotificationRepository;
import com.jansamadhan.repository.UserRepository;
import com.jansamadhan.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void createNotification(UUID userId, NotificationType type, String title, String body, String referenceId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .body(body)
                .referenceId(referenceId)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponseDTO> getUserNotifications(UUID userId, Pageable pageable) {
        Page<Notification> page = notificationRepository.findAll(pageable); // Need correct repo method in reality
        List<NotificationResponseDTO> content = page.getContent().stream()
                .filter(n -> n.getUser().getId().equals(userId))
                .map(notificationMapper::toNotificationResponseDTO)
                .collect(Collectors.toList());
        return PagedResponse.<NotificationResponseDTO>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .empty(page.isEmpty())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.findAll().stream()
                .filter(n -> n.getUser().getId().equals(userId) && !n.isRead())
                .count();
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(UUID userId) {
        List<Notification> unread = notificationRepository.findAll().stream()
                .filter(n -> n.getUser().getId().equals(userId) && !n.isRead())
                .collect(Collectors.toList());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
