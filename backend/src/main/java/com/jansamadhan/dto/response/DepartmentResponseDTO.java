package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartmentResponseDTO {
    private Long id;
    private String name;
    private String description;
}
