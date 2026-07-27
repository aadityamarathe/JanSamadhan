package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.request.WardRequestDTO;
import com.jansamadhan.dto.response.WardResponseDTO;
import com.jansamadhan.entity.Ward;
import org.springframework.stereotype.Component;

@Component
public class WardMapper {
    public WardResponseDTO toWardResponseDTO(Ward ward) {
        if (ward == null) {
            return null;
        }
        return WardResponseDTO.builder()
                .id(ward.getId())
                .name(ward.getName())
                .cityId(ward.getCity() != null ? ward.getCity().getId() : null)
                .cityName(ward.getCity() != null ? ward.getCity().getName() : null)
                .build();
    }

    public Ward toWard(WardRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Ward ward = new Ward();
        ward.setName(dto.getName());
        return ward;
    }
}
