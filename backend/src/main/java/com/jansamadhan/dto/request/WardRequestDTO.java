package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WardRequestDTO {
    @NotBlank
    private String name;
    @NotNull
    private Long cityId;
}
