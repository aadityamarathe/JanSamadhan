package com.jansamadhan.service.impl;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.mapper.UserMapper;
import com.jansamadhan.dto.request.AssignRoleRequestDTO;
import com.jansamadhan.dto.request.UpdateUserRequestDTO;
import com.jansamadhan.dto.response.UserProfileDTO;
import com.jansamadhan.dto.response.UserResponseDTO;
import com.jansamadhan.entity.Role;
import com.jansamadhan.entity.User;
import com.jansamadhan.repository.RoleRepository;
import com.jansamadhan.repository.UserRepository;
import com.jansamadhan.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toUserResponseDTO)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDTO getUserProfile(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toUserProfileDTO)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public UserResponseDTO updateUserProfile(UUID id, UpdateUserRequestDTO dto) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if(dto.getFullName() != null) user.setFullName(dto.getFullName());
        if(dto.getPhone() != null) user.setPhone(dto.getPhone());
        return userMapper.toUserResponseDTO(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserResponseDTO> getAllUsers(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        List<UserResponseDTO> content = page.getContent().stream()
                .map(userMapper::toUserResponseDTO)
                .collect(Collectors.toList());
        return PagedResponse.<UserResponseDTO>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional
    public void deactivateUser(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void assignRole(AssignRoleRequestDTO dto) {
        User user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        Role role = roleRepository.findByName(com.jansamadhan.enums.RoleName.valueOf(dto.getRoleName())).orElseThrow(() -> new RuntimeException("Role not found"));
        user.getRoles().add(role);
        userRepository.save(user);
    }
}
