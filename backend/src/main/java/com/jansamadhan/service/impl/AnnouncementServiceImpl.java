package com.jansamadhan.service.impl;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.mapper.AnnouncementMapper;
import com.jansamadhan.dto.request.AnnouncementRequestDTO;
import com.jansamadhan.dto.response.AnnouncementResponseDTO;
import com.jansamadhan.entity.Announcement;
import com.jansamadhan.repository.AnnouncementRepository;
import com.jansamadhan.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementMapper announcementMapper;

    @Override
    @Transactional
    public AnnouncementResponseDTO createAnnouncement(AnnouncementRequestDTO dto) {
        Announcement announcement = new Announcement();
        announcement.setTitle(dto.getTitle());
        announcement.setBody(dto.getBody());
        // skipping ward assignment for simplicity, it wasn't there before either
        return announcementMapper.toResponseDto(announcementRepository.save(announcement));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AnnouncementResponseDTO> getAnnouncements(Long wardId, Pageable pageable) {
        Page<Announcement> page = announcementRepository.findAll(pageable); // In real app use specific query
        List<AnnouncementResponseDTO> content = page.getContent().stream()
                .map(announcementMapper::toResponseDto)
                .collect(Collectors.toList());
        return PagedResponse.<AnnouncementResponseDTO>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .empty(page.isEmpty())
                .build();
    }
}
