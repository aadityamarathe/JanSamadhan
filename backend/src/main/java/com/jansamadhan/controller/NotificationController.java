package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.response.NotificationResponseDTO;
import com.jansamadhan.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification Management", description = "Endpoints for user notifications")
public class NotificationController {

    private final NotificationService notificationService;

    private UUID getCurrentUserId() {
        return UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @GetMapping("/")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PagedResponse<NotificationResponseDTO>> getUserNotifications(Pageable pageable) {
        return ApiResponse.<PagedResponse<NotificationResponseDTO>>builder()
                .success(true)
                .data(notificationService.getUserNotifications(getCurrentUserId(), pageable))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Long> getUnreadCount() {
        return ApiResponse.<Long>builder()
                .success(true)
                .data(notificationService.getUnreadCount(getCurrentUserId()))
                .timestamp(Instant.now())
                .build();
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Notification marked as read")
                .timestamp(Instant.now())
                .build();
    }

    @PatchMapping("/read-all")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> markAllAsRead() {
        notificationService.markAllAsRead(getCurrentUserId());
        return ApiResponse.<Void>builder()
                .success(true)
                .message("All notifications marked as read")
                .timestamp(Instant.now())
                .build();
    }
}
