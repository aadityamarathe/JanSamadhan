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
public class ComplaintAssignmentDTO {
    private Long id;
    private String officerName;
    private String officerDesignation;
    private String departmentName;
    private Instant assignedAt;
    private Instant unassignedAt;
    private String remarks;
}
