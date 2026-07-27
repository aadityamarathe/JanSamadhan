package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.request.WardRequestDTO;
import com.jansamadhan.dto.response.WardResponseDTO;
import com.jansamadhan.service.WardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wards")
@RequiredArgsConstructor
@Tag(name = "Ward Management", description = "Endpoints for wards")
public class WardController {

    private final WardService wardService;

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<WardResponseDTO> createWard(@Valid @RequestBody WardRequestDTO request) {
        return ApiResponse.<WardResponseDTO>builder()
                .success(true)
                .data(wardService.createWard(request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<WardResponseDTO> getWardById(@PathVariable Long id) {
        return ApiResponse.<WardResponseDTO>builder()
                .success(true)
                .data(wardService.getWardById(id))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/city/{cityId}")
    public ApiResponse<List<WardResponseDTO>> getWardsByCity(@PathVariable Long cityId) {
        return ApiResponse.<List<WardResponseDTO>>builder()
                .success(true)
                .data(wardService.getWardsByCity(cityId))
                .timestamp(Instant.now())
                .build();
    }
}
