package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.request.DepartmentRequestDTO;
import com.jansamadhan.dto.response.DepartmentResponseDTO;
import com.jansamadhan.service.DepartmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Department Management")
public class DepartmentController {
    private final DepartmentService departmentService;

    @GetMapping
    public ApiResponse<List<DepartmentResponseDTO>> getAllDepartments() {
        return ApiResponse.<List<DepartmentResponseDTO>>builder().success(true).data(departmentService.getAllDepartments()).timestamp(Instant.now()).build();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DepartmentResponseDTO> createDepartment(@Valid @RequestBody DepartmentRequestDTO request) {
        return ApiResponse.<DepartmentResponseDTO>builder().success(true).data(departmentService.createDepartment(request)).timestamp(Instant.now()).build();
    }
}
