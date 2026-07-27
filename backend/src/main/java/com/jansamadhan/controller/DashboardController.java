package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.response.AdminDashboardDTO;
import com.jansamadhan.dto.response.CitizenDashboardDTO;
import com.jansamadhan.dto.response.OfficerDashboardDTO;
import com.jansamadhan.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard")
public class DashboardController {
    
    private final DashboardService dashboardService;

    private UUID getCurrentUserId() {
        return UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @GetMapping("/citizen")
    @PreAuthorize("hasRole('CITIZEN')")
    public ApiResponse<CitizenDashboardDTO> getCitizenDashboard() {
        return ApiResponse.<CitizenDashboardDTO>builder().success(true).data(dashboardService.getCitizenDashboard(getCurrentUserId())).timestamp(Instant.now()).build();
    }

    @GetMapping("/officer")
    @PreAuthorize("hasRole('OFFICER')")
    public ApiResponse<OfficerDashboardDTO> getOfficerDashboard() {
        return ApiResponse.<OfficerDashboardDTO>builder().success(true).data(dashboardService.getOfficerDashboard(getCurrentUserId())).timestamp(Instant.now()).build();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminDashboardDTO> getAdminDashboard() {
        return ApiResponse.<AdminDashboardDTO>builder().success(true).data(dashboardService.getAdminDashboard()).timestamp(Instant.now()).build();
    }
}
