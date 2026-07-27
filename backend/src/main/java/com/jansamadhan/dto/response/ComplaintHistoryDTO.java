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
public class ComplaintHistoryDTO {
    private Long id;
    private String oldStatus;
    private String newStatus;
    private String changedBy;
    private Instant changedAt;
    private String remarks;
}
