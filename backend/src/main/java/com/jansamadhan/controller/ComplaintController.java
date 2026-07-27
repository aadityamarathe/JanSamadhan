package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.AssignComplaintRequestDTO;
import com.jansamadhan.dto.request.CreateComplaintRequestDTO;
import com.jansamadhan.dto.request.UpdateComplaintStatusRequestDTO;
import com.jansamadhan.dto.response.ComplaintDetailResponseDTO;
import com.jansamadhan.dto.response.ComplaintListResponseDTO;
import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.enums.Priority;
import com.jansamadhan.service.ComplaintService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
@Tag(name = "Complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    @PreAuthorize("hasRole('CITIZEN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ComplaintDetailResponseDTO> createComplaint(
            @Valid @RequestPart("data") CreateComplaintRequestDTO request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        
        UUID citizenId = getCurrentUserId();
        ComplaintDetailResponseDTO response = complaintService.createComplaint(request, images, citizenId);
        return ApiResponse.success("Complaint created successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<ComplaintDetailResponseDTO> getComplaintById(@PathVariable UUID id) {
        return ApiResponse.success(complaintService.getComplaintById(id));
    }

    @GetMapping("/track/{trackingCode}")
    public ApiResponse<ComplaintDetailResponseDTO> getComplaintByTrackingCode(@PathVariable String trackingCode) {
        return ApiResponse.success(complaintService.getComplaintByTrackingCode(trackingCode));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CITIZEN')")
    public ApiResponse<PagedResponse<ComplaintListResponseDTO>> getMyComplaints(
            @PageableDefault(size = 20) Pageable pageable) {
        UUID citizenId = getCurrentUserId();
        return ApiResponse.success(complaintService.getMyComplaints(citizenId, pageable));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OFFICER','DEPT_HEAD','ADMIN','SUPER_ADMIN')")
    public ApiResponse<PagedResponse<ComplaintListResponseDTO>> getFilteredComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long wardId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 20) Pageable pageable) {
            
        PagedResponse<ComplaintListResponseDTO> response = complaintService.getFilteredComplaints(
                status, categoryId, wardId, departmentId, priority, from, to, pageable);
        return ApiResponse.success(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OFFICER','DEPT_HEAD','ADMIN')")
    public ApiResponse<ComplaintDetailResponseDTO> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateComplaintStatusRequestDTO request) {
            
        String actorEmail = getCurrentUserEmail();
        return ApiResponse.success("Status updated successfully", complaintService.updateStatus(id, request, actorEmail));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('DEPT_HEAD','ADMIN')")
    public ApiResponse<ComplaintDetailResponseDTO> assignToOfficer(
            @PathVariable UUID id,
            @Valid @RequestBody AssignComplaintRequestDTO request) {
            
        String actorEmail = getCurrentUserEmail();
        return ApiResponse.success("Complaint assigned successfully", complaintService.assignToOfficer(id, request, actorEmail));
    }
    
    // --- Helper methods to abstract away getting user details from context
    
    private UUID getCurrentUserId() {
        // In a real app this would extract the user ID from the SecurityContext
        // For example:
        // CustomUserDetails details = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // return details.getId();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthenticated user");
        }
        // Dummy UUID parsing for illustration, assuming principal name is UUID
        try {
             return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
             // Fallback for mocked contexts
             return UUID.randomUUID();
        }
    }

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "system";
    }
}
