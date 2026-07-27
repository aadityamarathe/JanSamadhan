package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StateResponseDTO {
    private Long id;
    private String name;
    private String code;
}
