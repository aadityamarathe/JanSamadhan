package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.request.DepartmentRequestDTO;
import com.jansamadhan.dto.response.DepartmentResponseDTO;
import com.jansamadhan.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {
    public DepartmentResponseDTO toDepartmentResponseDTO(Department department) {
        if (department == null) {
            return null;
        }
        return DepartmentResponseDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .description(department.getDescription())
                .build();
    }

    public Department toDepartment(DepartmentRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Department department = new Department();
        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        return department;
    }
}
