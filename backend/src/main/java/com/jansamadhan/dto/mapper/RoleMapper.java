package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.RoleResponseDTO;
import com.jansamadhan.entity.Role;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleMapper {
    public RoleResponseDTO toRoleResponseDTO(Role role) {
        if (role == null) {
            return null;
        }
        return RoleResponseDTO.builder()
                .id(role.getId())
                .name(role.getName() != null ? role.getName().name() : null)
                .description(role.getDescription())
                .permissions(role.getPermissions() != null ? role.getPermissions().stream().map(p -> p.getCode()).collect(Collectors.toSet()) : Set.of())
                .build();
    }
}
