package com.jansamadhan.service.impl;

import com.jansamadhan.dto.mapper.WardMapper;
import com.jansamadhan.dto.request.WardRequestDTO;
import com.jansamadhan.dto.response.WardResponseDTO;
import com.jansamadhan.entity.Ward;
import com.jansamadhan.repository.WardRepository;
import com.jansamadhan.service.WardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class WardServiceImpl implements WardService {

    private final WardRepository wardRepository;
    private final WardMapper wardMapper;

    @Override
    @Transactional
    public WardResponseDTO createWard(WardRequestDTO dto) {
        Ward ward = wardMapper.toWard(dto);
        return wardMapper.toWardResponseDTO(wardRepository.save(ward));
    }

    @Override
    @Transactional(readOnly = true)
    public WardResponseDTO getWardById(Long id) {
        return wardRepository.findById(id)
                .map(wardMapper::toWardResponseDTO)
                .orElseThrow(() -> new RuntimeException("Ward not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WardResponseDTO> getWardsByCity(Long cityId) {
        return wardRepository.findAll().stream()
                .filter(w -> w.getCity() != null && w.getCity().getId().equals(cityId))
                .map(wardMapper::toWardResponseDTO)
                .collect(Collectors.toList());
    }
}
