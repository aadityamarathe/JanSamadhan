package com.jansamadhan.service;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.AssignRoleRequestDTO;
import com.jansamadhan.dto.request.UpdateUserRequestDTO;
import com.jansamadhan.dto.response.UserProfileDTO;
import com.jansamadhan.dto.response.UserResponseDTO;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface UserService {
    UserResponseDTO getUserById(UUID id);
    UserProfileDTO getUserProfile(UUID id);
    UserResponseDTO updateUserProfile(UUID id, UpdateUserRequestDTO dto);
    PagedResponse<UserResponseDTO> getAllUsers(Pageable pageable);
    void deactivateUser(UUID id);
    void assignRole(AssignRoleRequestDTO dto);
}
