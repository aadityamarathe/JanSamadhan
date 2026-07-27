package com.jansamadhan.service.impl;

import com.jansamadhan.dto.mapper.DepartmentMapper;
import com.jansamadhan.dto.request.DepartmentRequestDTO;
import com.jansamadhan.dto.response.DepartmentResponseDTO;
import com.jansamadhan.entity.Department;
import com.jansamadhan.repository.DepartmentRepository;
import com.jansamadhan.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    public DepartmentResponseDTO createDepartment(DepartmentRequestDTO dto) {
        Department department = departmentMapper.toDepartment(dto);
        return departmentMapper.toDepartmentResponseDTO(departmentRepository.save(department));
    }

    @Override
    @Transactional
    public DepartmentResponseDTO updateDepartment(Long id, DepartmentRequestDTO dto) {
        Department department = departmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Department not found"));
        // update logic
        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        return departmentMapper.toDepartmentResponseDTO(departmentRepository.save(department));
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponseDTO getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .map(departmentMapper::toDepartmentResponseDTO)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponseDTO> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(departmentMapper::toDepartmentResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Department not found"));
        department.setDeleted(true);
        departmentRepository.save(department);
    }
}
