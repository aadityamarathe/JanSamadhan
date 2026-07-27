package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AssignRoleRequestDTO {
    @NotNull
    private UUID userId;
    @NotNull
    private String roleName;
}
