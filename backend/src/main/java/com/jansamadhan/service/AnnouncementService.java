package com.jansamadhan.service;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.AnnouncementRequestDTO;
import com.jansamadhan.dto.response.AnnouncementResponseDTO;
import org.springframework.data.domain.Pageable;

public interface AnnouncementService {
    AnnouncementResponseDTO createAnnouncement(AnnouncementRequestDTO dto);
    PagedResponse<AnnouncementResponseDTO> getAnnouncements(Long wardId, Pageable pageable);
}
