package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateOfficerRequestDTO {
    @NotNull
    private UUID userId;
    @NotNull
    private Long departmentId;
    private Long wardId;
    private String designation;
}
