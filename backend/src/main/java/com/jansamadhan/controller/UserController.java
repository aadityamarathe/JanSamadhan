package com.jansamadhan.controller;

import com.jansamadhan.common.ApiResponse;
import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.AssignRoleRequestDTO;
import com.jansamadhan.dto.request.UpdateUserRequestDTO;
import com.jansamadhan.dto.response.UserProfileDTO;
import com.jansamadhan.dto.response.UserResponseDTO;
import com.jansamadhan.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for user profile and management")
public class UserController {
    
    private final UserService userService;

    private UUID getCurrentUserId() {
        return UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<UserProfileDTO> getCurrentUser() {
        return ApiResponse.<UserProfileDTO>builder()
                .success(true)
                .data(userService.getUserProfile(getCurrentUserId()))
                .timestamp(Instant.now())
                .build();
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<UserResponseDTO> updateCurrentUser(@Valid @RequestBody UpdateUserRequestDTO request) {
        return ApiResponse.<UserResponseDTO>builder()
                .success(true)
                .data(userService.updateUserProfile(getCurrentUserId(), request))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PagedResponse<UserResponseDTO>> getAllUsers(Pageable pageable) {
        return ApiResponse.<PagedResponse<UserResponseDTO>>builder()
                .success(true)
                .data(userService.getAllUsers(pageable))
                .timestamp(Instant.now())
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserResponseDTO> getUserById(@PathVariable UUID id) {
        return ApiResponse.<UserResponseDTO>builder()
                .success(true)
                .data(userService.getUserById(id))
                .timestamp(Instant.now())
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deactivateUser(@PathVariable UUID id) {
        userService.deactivateUser(id);
        return ApiResponse.<Void>builder().success(true).message("User deactivated").timestamp(Instant.now()).build();
    }

    @PostMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> assignRole(@PathVariable UUID id, @Valid @RequestBody AssignRoleRequestDTO request) {
        request.setUserId(id);
        userService.assignRole(request);
        return ApiResponse.<Void>builder().success(true).message("Role assigned").timestamp(Instant.now()).build();
    }
}
