package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.CreateOfficerRequestDTO;
import com.jansamadhan.dto.request.UpdateOfficerRequestDTO;
import com.jansamadhan.dto.response.OfficerResponseDTO;
import com.jansamadhan.service.OfficerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/officers")
@RequiredArgsConstructor
@Tag(name = "Officer Management", description = "Endpoints for officer management")
public class OfficerController {

    private final OfficerService officerService;

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<OfficerResponseDTO> createOfficer(@Valid @RequestBody CreateOfficerRequestDTO request) {
        return ApiResponse.<OfficerResponseDTO>builder()
                .success(true)
                .data(officerService.createOfficer(request))
                .timestamp(Instant.now())
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<OfficerResponseDTO> updateOfficer(@PathVariable Long id, @Valid @RequestBody UpdateOfficerRequestDTO request) {
        return ApiResponse.<OfficerResponseDTO>builder()
                .success(true)
                .data(officerService.updateOfficer(id, request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PagedResponse<OfficerResponseDTO>> getAllOfficers(Pageable pageable) {
        return ApiResponse.<PagedResponse<OfficerResponseDTO>>builder()
                .success(true)
                .data(officerService.getAllOfficers(pageable))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<OfficerResponseDTO> getOfficerById(@PathVariable Long id) {
        return ApiResponse.<OfficerResponseDTO>builder()
                .success(true)
                .data(officerService.getOfficerById(id))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/department/{deptId}")
    public ApiResponse<List<OfficerResponseDTO>> getOfficersByDepartment(@PathVariable Long deptId) {
        return ApiResponse.<List<OfficerResponseDTO>>builder()
                .success(true)
                .data(officerService.getOfficersByDepartment(deptId))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/ward/{wardId}")
    public ApiResponse<List<OfficerResponseDTO>> getOfficersByWard(@PathVariable Long wardId) {
        return ApiResponse.<List<OfficerResponseDTO>>builder()
                .success(true)
                .data(officerService.getOfficersByWard(wardId))
                .timestamp(Instant.now())
                .build();
    }
}
