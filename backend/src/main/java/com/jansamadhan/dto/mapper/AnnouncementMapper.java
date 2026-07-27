package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.AnnouncementResponseDTO;
import com.jansamadhan.entity.Announcement;
import org.springframework.stereotype.Component;

@Component
public class AnnouncementMapper {
    public AnnouncementResponseDTO toResponseDto(Announcement announcement) {
        if (announcement == null) {
            return null;
        }
        return AnnouncementResponseDTO.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .body(announcement.getBody())
                .publishedAt(announcement.getPublishedAt())
                .wardId(announcement.getWard() != null ? announcement.getWard().getId() : null)
                .wardName(announcement.getWard() != null ? announcement.getWard().getName() : null)
                .build();
    }
}
