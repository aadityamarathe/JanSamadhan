package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartmentRequestDTO {
    @NotBlank
    private String name;
    private String description;
}
