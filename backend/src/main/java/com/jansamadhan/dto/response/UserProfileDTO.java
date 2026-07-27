package com.jansamadhan.dto.response;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserProfileDTO {
    private UUID id;
    private String fullName;
    private String email;
    private String phone;
    private boolean isEmailVerified;
    private boolean isPhoneVerified;
    private Instant createdAt;
}
