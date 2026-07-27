package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.dto.request.CategoryRequestDTO;
import com.jansamadhan.dto.response.CategoryResponseDTO;
import com.jansamadhan.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Category Management", description = "Endpoints for category management")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO request) {
        return ApiResponse.<CategoryResponseDTO>builder()
                .success(true)
                .data(categoryService.createCategory(request))
                .timestamp(Instant.now())
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CategoryResponseDTO> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequestDTO request) {
        return ApiResponse.<CategoryResponseDTO>builder()
                .success(true)
                .data(categoryService.updateCategory(id, request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/")
    public ApiResponse<List<CategoryResponseDTO>> getAllCategories() {
        return ApiResponse.<List<CategoryResponseDTO>>builder()
                .success(true)
                .data(categoryService.getAllCategories())
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CategoryResponseDTO> getCategoryById(@PathVariable Long id) {
        return ApiResponse.<CategoryResponseDTO>builder()
                .success(true)
                .data(categoryService.getCategoryById(id))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/department/{deptId}")
    public ApiResponse<List<CategoryResponseDTO>> getCategoriesByDepartment(@PathVariable Long deptId) {
        return ApiResponse.<List<CategoryResponseDTO>>builder()
                .success(true)
                .data(categoryService.getCategoriesByDepartment(deptId))
                .timestamp(Instant.now())
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Category soft deleted")
                .timestamp(Instant.now())
                .build();
    }
}
