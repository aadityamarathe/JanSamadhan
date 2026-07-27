package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.ComplaintHistoryDTO;
import com.jansamadhan.entity.ComplaintHistory;
import org.springframework.stereotype.Component;

@Component
public class ComplaintHistoryMapper {
    public ComplaintHistoryDTO toDto(ComplaintHistory complaintHistory) {
        if (complaintHistory == null) {
            return null;
        }
        return ComplaintHistoryDTO.builder()
                .id(complaintHistory.getId())
                .oldStatus(complaintHistory.getOldStatus() != null ? complaintHistory.getOldStatus().name() : null)
                .newStatus(complaintHistory.getNewStatus() != null ? complaintHistory.getNewStatus().name() : null)
                .changedBy(complaintHistory.getChangedBy())
                .changedAt(complaintHistory.getCreatedAt())
                .remarks(complaintHistory.getRemarks())
                .build();
    }
}
