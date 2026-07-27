package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.ComplaintImageDTO;
import com.jansamadhan.entity.ComplaintImage;
import org.springframework.stereotype.Component;

@Component
public class ComplaintImageMapper {
    public ComplaintImageDTO toDto(ComplaintImage complaintImage) {
        if (complaintImage == null) {
            return null;
        }
        return ComplaintImageDTO.builder()
                .id(complaintImage.getId())
                .url(complaintImage.getUrl())
                .originalFileName(complaintImage.getOriginalFileName())
                .uploadedAt(complaintImage.getCreatedAt())
                .build();
    }
}
