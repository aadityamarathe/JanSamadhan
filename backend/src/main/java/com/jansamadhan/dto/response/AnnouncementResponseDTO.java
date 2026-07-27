package com.jansamadhan.dto.response;

import lombok.*;
import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnnouncementResponseDTO {
    private Long id;
    private String title;
    private String body;
    private Long wardId;
    private String wardName;
    private Instant publishedAt;
}
