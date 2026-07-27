package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.response.ComplaintTrendDTO;
import com.jansamadhan.service.AnalyticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Endpoints for system analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/trends")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ComplaintTrendDTO>> getComplaintTrends(@RequestParam(defaultValue = "30") int days) {
        return ApiResponse.<List<ComplaintTrendDTO>>builder()
                .success(true)
                .data(analyticsService.getComplaintTrends(days))
                .timestamp(Instant.now())
                .build();
    }
}
