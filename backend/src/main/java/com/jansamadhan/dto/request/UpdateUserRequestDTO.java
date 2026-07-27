package com.jansamadhan.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateUserRequestDTO {
    @Size(max=100)
    private String fullName;
    private String phone;
}
