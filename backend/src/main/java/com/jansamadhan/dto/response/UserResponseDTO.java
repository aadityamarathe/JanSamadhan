package com.jansamadhan.dto.response;

import lombok.*;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponseDTO {
    private UUID id;
    private String fullName;
    private String email;
    private String phone;
    private boolean isActive;
    private boolean isEmailVerified;
    private Set<String> roles;
    private Instant createdAt;
}
