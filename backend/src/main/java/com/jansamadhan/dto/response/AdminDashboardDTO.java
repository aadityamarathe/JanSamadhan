package com.jansamadhan.dto.response;

import lombok.*;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminDashboardDTO {
    private long totalComplaints;
    private long openComplaints;
    private long resolvedComplaints;
    private long escalatedComplaints;
    private double avgResolutionHours;
    private double slaCompliancePercent;
    private Map<String, Long> complaintsByStatus;
    private Map<String, Long> complaintsByDepartment;
    private Map<String, Long> complaintsByCategory;
}
