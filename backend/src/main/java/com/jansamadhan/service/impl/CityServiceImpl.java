package com.jansamadhan.service.impl;

import com.jansamadhan.dto.mapper.CityMapper;
import com.jansamadhan.dto.request.CityRequestDTO;
import com.jansamadhan.dto.response.CityResponseDTO;
import com.jansamadhan.entity.City;
import com.jansamadhan.repository.CityRepository;
import com.jansamadhan.service.CityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final CityMapper cityMapper;

    @Override
    @Transactional
    public CityResponseDTO createCity(CityRequestDTO dto) {
        City city = cityMapper.toCity(dto);
        return cityMapper.toCityResponseDTO(cityRepository.save(city));
    }

    @Override
    @Transactional(readOnly = true)
    public CityResponseDTO getCityById(Long id) {
        return cityRepository.findById(id)
                .map(cityMapper::toCityResponseDTO)
                .orElseThrow(() -> new RuntimeException("City not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CityResponseDTO> getCitiesByState(Long stateId) {
        return cityRepository.findAll().stream()
                .filter(c -> c.getState() != null && c.getState().getId().equals(stateId))
                .map(cityMapper::toCityResponseDTO)
                .collect(Collectors.toList());
    }
}
