package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StateRequestDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String code;
}
