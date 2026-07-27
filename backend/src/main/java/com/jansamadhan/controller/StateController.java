package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.request.StateRequestDTO;
import com.jansamadhan.dto.response.StateResponseDTO;
import com.jansamadhan.service.StateService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/states")
@RequiredArgsConstructor
@Tag(name = "State Management", description = "Endpoints for states")
public class StateController {

    private final StateService stateService;

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StateResponseDTO> createState(@Valid @RequestBody StateRequestDTO request) {
        return ApiResponse.<StateResponseDTO>builder()
                .success(true)
                .data(stateService.createState(request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/")
    public ApiResponse<List<StateResponseDTO>> getAllStates() {
        return ApiResponse.<List<StateResponseDTO>>builder()
                .success(true)
                .data(stateService.getAllStates())
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<StateResponseDTO> getStateById(@PathVariable Long id) {
        return ApiResponse.<StateResponseDTO>builder()
                .success(true)
                .data(stateService.getStateById(id))
                .timestamp(Instant.now())
                .build();
    }
}
