package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.request.FeedbackRequestDTO;
import com.jansamadhan.dto.response.FeedbackResponseDTO;
import com.jansamadhan.service.FeedbackService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/complaints/{complaintId}/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    @PreAuthorize("hasRole('CITIZEN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<FeedbackResponseDTO> submitFeedback(
            @PathVariable UUID complaintId,
            @Valid @RequestBody FeedbackRequestDTO request) {
            
        UUID citizenId = getCurrentUserId();
        FeedbackResponseDTO response = feedbackService.submitFeedback(complaintId, request, citizenId);
        return ApiResponse.success("Feedback submitted successfully", response);
    }
    
    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthenticated user");
        }
        try {
             return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
             return UUID.randomUUID();
        }
    }
}
