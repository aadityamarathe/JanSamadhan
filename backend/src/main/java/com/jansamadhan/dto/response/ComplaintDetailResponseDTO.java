package com.jansamadhan.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintDetailResponseDTO {
    private UUID id;
    private String trackingCode;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String categoryName;
    private String departmentName;
    private String citizenName;
    private String citizenEmail;
    private Double latitude;
    private Double longitude;
    private String addressText;
    private String wardName;
    private List<ComplaintImageDTO> images;
    private List<ComplaintHistoryDTO> timeline;
    private ComplaintAssignmentDTO currentAssignment;
    private FeedbackResponseDTO feedback;
    private Instant createdAt;
    private Instant updatedAt;
    private Set<String> allowedNextStatuses;
}
