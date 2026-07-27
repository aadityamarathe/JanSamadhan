package com.jansamadhan.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnnouncementRequestDTO {
    @NotBlank
    private String title;
    @NotBlank
    private String body;
    private Long wardId;
}
