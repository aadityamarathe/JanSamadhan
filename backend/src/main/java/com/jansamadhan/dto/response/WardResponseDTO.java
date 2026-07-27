package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WardResponseDTO {
    private Long id;
    private String name;
    private Long cityId;
    private String cityName;
}
