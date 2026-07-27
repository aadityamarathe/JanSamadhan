package com.jansamadhan.dto.response;

import lombok.*;
import java.util.Set;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RoleResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Set<String> permissions;
}
