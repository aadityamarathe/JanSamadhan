package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.ComplaintAssignmentDTO;
import com.jansamadhan.entity.ComplaintAssignment;
import org.springframework.stereotype.Component;

@Component
public class ComplaintAssignmentMapper {
    public ComplaintAssignmentDTO toDto(ComplaintAssignment complaintAssignment) {
        if (complaintAssignment == null) {
            return null;
        }
        return ComplaintAssignmentDTO.builder()
                .id(complaintAssignment.getId())
                .officerName(complaintAssignment.getOfficer() != null && complaintAssignment.getOfficer().getUser() != null ? complaintAssignment.getOfficer().getUser().getFullName() : null)
                .officerDesignation(complaintAssignment.getOfficer() != null ? complaintAssignment.getOfficer().getDesignation() : null)
                .departmentName(complaintAssignment.getOfficer() != null && complaintAssignment.getOfficer().getDepartment() != null ? complaintAssignment.getOfficer().getDepartment().getName() : null)
                .assignedAt(complaintAssignment.getAssignedAt())
                .unassignedAt(complaintAssignment.getUnassignedAt())
                .remarks(complaintAssignment.getRemarks())
                .build();
    }
}
