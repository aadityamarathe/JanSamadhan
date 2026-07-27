package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.UserProfileDTO;
import com.jansamadhan.dto.response.UserResponseDTO;
import com.jansamadhan.entity.User;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserResponseDTO toUserResponseDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserResponseDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .isActive(user.isActive())
                .isEmailVerified(user.isEmailVerified())
                .roles(user.getRoles() != null ? user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet()) : Set.of())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserProfileDTO toUserProfileDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserProfileDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .isEmailVerified(user.isEmailVerified())
                .isPhoneVerified(user.isPhoneVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
