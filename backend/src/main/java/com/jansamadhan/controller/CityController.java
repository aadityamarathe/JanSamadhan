package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.request.CityRequestDTO;
import com.jansamadhan.dto.response.CityResponseDTO;
import com.jansamadhan.service.CityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
@Tag(name = "City Management", description = "Endpoints for cities")
public class CityController {

    private final CityService cityService;

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CityResponseDTO> createCity(@Valid @RequestBody CityRequestDTO request) {
        return ApiResponse.<CityResponseDTO>builder()
                .success(true)
                .data(cityService.createCity(request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CityResponseDTO> getCityById(@PathVariable Long id) {
        return ApiResponse.<CityResponseDTO>builder()
                .success(true)
                .data(cityService.getCityById(id))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/state/{stateId}")
    public ApiResponse<List<CityResponseDTO>> getCitiesByState(@PathVariable Long stateId) {
        return ApiResponse.<List<CityResponseDTO>>builder()
                .success(true)
                .data(cityService.getCitiesByState(stateId))
                .timestamp(Instant.now())
                .build();
    }
}
