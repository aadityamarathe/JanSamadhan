package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OfficerDashboardDTO {
    private long assignedComplaints;
    private long inProgressComplaints;
    private long resolvedToday;
    private long pendingReview;
}
