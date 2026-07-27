package com.jansamadhan.service;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.CreateOfficerRequestDTO;
import com.jansamadhan.dto.request.UpdateOfficerRequestDTO;
import com.jansamadhan.dto.response.OfficerResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OfficerService {
    OfficerResponseDTO createOfficer(CreateOfficerRequestDTO dto);
    OfficerResponseDTO updateOfficer(Long id, UpdateOfficerRequestDTO dto);
    OfficerResponseDTO getOfficerById(Long id);
    List<OfficerResponseDTO> getOfficersByDepartment(Long departmentId);
    List<OfficerResponseDTO> getOfficersByWard(Long wardId);
    PagedResponse<OfficerResponseDTO> getAllOfficers(Pageable pageable);
}
