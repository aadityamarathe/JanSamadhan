package com.jansamadhan.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintImageDTO {
    private Long id;
    private String url;
    private String originalFileName;
    private Instant uploadedAt;
}
