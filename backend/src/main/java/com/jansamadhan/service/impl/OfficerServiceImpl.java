package com.jansamadhan.service.impl;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.mapper.OfficerMapper;
import com.jansamadhan.dto.request.CreateOfficerRequestDTO;
import com.jansamadhan.dto.request.UpdateOfficerRequestDTO;
import com.jansamadhan.dto.response.OfficerResponseDTO;
import com.jansamadhan.entity.Officer;
import com.jansamadhan.repository.DepartmentRepository;
import com.jansamadhan.repository.OfficerRepository;
import com.jansamadhan.repository.UserRepository;
import com.jansamadhan.repository.WardRepository;
import com.jansamadhan.service.OfficerService;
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
public class OfficerServiceImpl implements OfficerService {

    private final OfficerRepository officerRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final WardRepository wardRepository;
    private final OfficerMapper officerMapper;

    @Override
    @Transactional
    public OfficerResponseDTO createOfficer(CreateOfficerRequestDTO dto) {
        log.info("Creating new officer");
        // Logic will involve setting user, department, ward. Simplified here for structure.
        Officer officer = new Officer();
        officer.setDesignation(dto.getDesignation());
        return officerMapper.toOfficerResponseDTO(officerRepository.save(officer));
    }

    @Override
    @Transactional
    public OfficerResponseDTO updateOfficer(Long id, UpdateOfficerRequestDTO dto) {
        Officer officer = officerRepository.findById(id).orElseThrow(() -> new RuntimeException("Officer not found"));
        // update fields
        return officerMapper.toOfficerResponseDTO(officerRepository.save(officer));
    }

    @Override
    @Transactional(readOnly = true)
    public OfficerResponseDTO getOfficerById(Long id) {
        return officerRepository.findById(id)
                .map(officerMapper::toOfficerResponseDTO)
                .orElseThrow(() -> new RuntimeException("Officer not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfficerResponseDTO> getOfficersByDepartment(Long departmentId) {
        // Pseudo implementation
        return officerRepository.findAll().stream()
                .filter(o -> o.getDepartment() != null && o.getDepartment().getId().equals(departmentId))
                .map(officerMapper::toOfficerResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfficerResponseDTO> getOfficersByWard(Long wardId) {
        // Pseudo implementation
        return officerRepository.findAll().stream()
                .filter(o -> o.getWard() != null && o.getWard().getId().equals(wardId))
                .map(officerMapper::toOfficerResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OfficerResponseDTO> getAllOfficers(Pageable pageable) {
        Page<Officer> page = officerRepository.findAll(pageable);
        List<OfficerResponseDTO> content = page.getContent().stream()
                .map(officerMapper::toOfficerResponseDTO)
                .collect(Collectors.toList());
        return PagedResponse.<OfficerResponseDTO>builder()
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
