package com.jansamadhan.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintListResponseDTO {
    private UUID id;
    private String trackingCode;
    private String title;
    private String status;
    private String priority;
    private String categoryName;
    private String wardName;
    private Instant createdAt;
    private int imageCount;
}
