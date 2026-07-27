package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.AnnouncementRequestDTO;
import com.jansamadhan.dto.response.AnnouncementResponseDTO;
import com.jansamadhan.service.AnnouncementService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/announcements")
@RequiredArgsConstructor
@Tag(name = "Announcement Management", description = "Endpoints for announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AnnouncementResponseDTO> createAnnouncement(@Valid @RequestBody AnnouncementRequestDTO request) {
        return ApiResponse.<AnnouncementResponseDTO>builder()
                .success(true)
                .data(announcementService.createAnnouncement(request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/")
    public ApiResponse<PagedResponse<AnnouncementResponseDTO>> getAnnouncements(
            @RequestParam(required = false) Long wardId,
            Pageable pageable) {
        return ApiResponse.<PagedResponse<AnnouncementResponseDTO>>builder()
                .success(true)
                .data(announcementService.getAnnouncements(wardId, pageable))
                .timestamp(Instant.now())
                .build();
    }
}
