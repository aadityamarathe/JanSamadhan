package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CategoryRequestDTO {
    @NotBlank
    private String name;
    private String description;
    @NotNull
    private Long departmentId;
}
