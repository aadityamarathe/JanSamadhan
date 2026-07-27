package com.jansamadhan.dto.response;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OfficerResponseDTO {
    private Long id;
    private UUID userId;
    private String fullName;
    private String email;
    private String departmentName;
    private String wardName;
    private String designation;
    private boolean isActive;
}
