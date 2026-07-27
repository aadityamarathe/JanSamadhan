package com.jansamadhan.service;

import com.jansamadhan.dto.request.WardRequestDTO;
import com.jansamadhan.dto.response.WardResponseDTO;

import java.util.List;

public interface WardService {
    WardResponseDTO createWard(WardRequestDTO dto);
    WardResponseDTO getWardById(Long id);
    List<WardResponseDTO> getWardsByCity(Long cityId);
}
