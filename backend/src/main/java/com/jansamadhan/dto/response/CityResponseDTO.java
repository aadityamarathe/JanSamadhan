package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CityResponseDTO {
    private Long id;
    private String name;
    private Long stateId;
    private String stateName;
}
