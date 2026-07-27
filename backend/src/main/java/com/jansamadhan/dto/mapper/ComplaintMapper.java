package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.request.CreateComplaintRequestDTO;
import com.jansamadhan.dto.response.ComplaintDetailResponseDTO;
import com.jansamadhan.dto.response.ComplaintListResponseDTO;
import com.jansamadhan.entity.Complaint;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ComplaintMapper {

    private final ComplaintImageMapper complaintImageMapper;
    private final ComplaintHistoryMapper complaintHistoryMapper;
    private final ComplaintAssignmentMapper complaintAssignmentMapper;
    private final FeedbackMapper feedbackMapper;

    public ComplaintListResponseDTO toListDto(Complaint complaint) {
        if (complaint == null) {
            return null;
        }
        return ComplaintListResponseDTO.builder()
                .id(complaint.getId())
                .title(complaint.getTitle())
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .trackingCode(complaint.getTrackingCode())
                .createdAt(complaint.getCreatedAt())
                .categoryName(complaint.getCategory() != null ? complaint.getCategory().getName() : null)
                .wardName(complaint.getLocation() != null && complaint.getLocation().getWard() != null ? complaint.getLocation().getWard().getName() : null)
                .imageCount(complaint.getImages() != null ? complaint.getImages().size() : 0)
                .build();
    }

    public ComplaintDetailResponseDTO toDetailDto(Complaint complaint) {
        if (complaint == null) {
            return null;
        }
        
        ComplaintDetailResponseDTO.ComplaintDetailResponseDTOBuilder builder = ComplaintDetailResponseDTO.builder()
                .id(complaint.getId())
                .trackingCode(complaint.getTrackingCode())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt());

        if (complaint.getCategory() != null) {
            builder.categoryName(complaint.getCategory().getName());
            if (complaint.getCategory().getDepartment() != null) {
                builder.departmentName(complaint.getCategory().getDepartment().getName());
            }
        }

        if (complaint.getCitizen() != null) {
            builder.citizenName(complaint.getCitizen().getFullName());
            builder.citizenEmail(complaint.getCitizen().getEmail());
        }

        if (complaint.getLocation() != null) {
            builder.latitude(complaint.getLocation().getLatitude());
            builder.longitude(complaint.getLocation().getLongitude());
            builder.addressText(complaint.getLocation().getAddressText());
            if (complaint.getLocation().getWard() != null) {
                builder.wardName(complaint.getLocation().getWard().getName());
            }
        }

        if (complaint.getImages() != null) {
            builder.images(complaint.getImages().stream().map(complaintImageMapper::toDto).collect(Collectors.toList()));
        }

        if (complaint.getHistory() != null) {
            builder.timeline(complaint.getHistory().stream().map(complaintHistoryMapper::toDto).collect(Collectors.toList()));
        }
        
        // Find current assignment based on logic (assuming first or some property, but here just checking list)
        if (complaint.getAssignments() != null && !complaint.getAssignments().isEmpty()) {
            builder.currentAssignment(complaintAssignmentMapper.toDto(complaint.getAssignments().get(0))); // Simplified logic
        }

        return builder.build();
    }

    public Complaint toEntity(CreateComplaintRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }
        Complaint complaint = new Complaint();
        complaint.setTitle(requestDTO.getTitle());
        complaint.setDescription(requestDTO.getDescription());
        return complaint;
    }
}
