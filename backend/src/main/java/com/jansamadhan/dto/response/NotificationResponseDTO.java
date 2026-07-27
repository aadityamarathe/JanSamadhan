package com.jansamadhan.dto.response;

import lombok.*;
import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class NotificationResponseDTO {
    private Long id;
    private String type;
    private String title;
    private String body;
    private boolean isRead;
    private String referenceId;
    private Instant createdAt;
}
