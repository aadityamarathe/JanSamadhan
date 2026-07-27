package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CitizenDashboardDTO {
    private long totalComplaints;
    private long openComplaints;
    private long resolvedComplaints;
    private long closedComplaints;
}
