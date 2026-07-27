package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.OfficerResponseDTO;
import com.jansamadhan.entity.Officer;
import org.springframework.stereotype.Component;

@Component
public class OfficerMapper {
    public OfficerResponseDTO toOfficerResponseDTO(Officer officer) {
        if (officer == null) {
            return null;
        }
        return OfficerResponseDTO.builder()
                .id(officer.getId())
                .designation(officer.getDesignation())
                .userId(officer.getUser() != null ? officer.getUser().getId() : null)
                .fullName(officer.getUser() != null ? officer.getUser().getFullName() : null)
                .email(officer.getUser() != null ? officer.getUser().getEmail() : null)
                .departmentName(officer.getDepartment() != null ? officer.getDepartment().getName() : null)
                .wardName(officer.getWard() != null ? officer.getWard().getName() : null)
                .build();
    }
}
