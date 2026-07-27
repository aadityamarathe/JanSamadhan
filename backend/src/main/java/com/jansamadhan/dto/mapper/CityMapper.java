package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.request.CityRequestDTO;
import com.jansamadhan.dto.response.CityResponseDTO;
import com.jansamadhan.entity.City;
import org.springframework.stereotype.Component;

@Component
public class CityMapper {
    public CityResponseDTO toCityResponseDTO(City city) {
        if (city == null) {
            return null;
        }
        return CityResponseDTO.builder()
                .id(city.getId())
                .name(city.getName())
                .stateId(city.getState() != null ? city.getState().getId() : null)
                .stateName(city.getState() != null ? city.getState().getName() : null)
                .build();
    }

    public City toCity(CityRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        City city = new City();
        city.setName(dto.getName());
        return city;
    }
}
