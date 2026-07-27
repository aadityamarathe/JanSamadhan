package com.jansamadhan.service;

import com.jansamadhan.dto.request.CityRequestDTO;
import com.jansamadhan.dto.response.CityResponseDTO;

import java.util.List;

public interface CityService {
    CityResponseDTO createCity(CityRequestDTO dto);
    CityResponseDTO getCityById(Long id);
    List<CityResponseDTO> getCitiesByState(Long stateId);
}
