package com.jansamadhan.service;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.dto.request.AssignComplaintRequestDTO;
import com.jansamadhan.dto.request.CreateComplaintRequestDTO;
import com.jansamadhan.dto.request.UpdateComplaintStatusRequestDTO;
import com.jansamadhan.dto.response.ComplaintDetailResponseDTO;
import com.jansamadhan.dto.response.ComplaintListResponseDTO;
import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.enums.Priority;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ComplaintService {
    ComplaintDetailResponseDTO createComplaint(CreateComplaintRequestDTO request, List<MultipartFile> images, UUID citizenId);
    
    ComplaintDetailResponseDTO getComplaintById(UUID id);
    
    ComplaintDetailResponseDTO getComplaintByTrackingCode(String trackingCode);
    
    PagedResponse<ComplaintListResponseDTO> getMyComplaints(UUID citizenId, Pageable pageable);
    
    PagedResponse<ComplaintListResponseDTO> getFilteredComplaints(
            ComplaintStatus status, Long categoryId, Long wardId, Long departmentId,
            Priority priority, Instant from, Instant to, Pageable pageable);
            
    ComplaintDetailResponseDTO updateStatus(UUID complaintId, UpdateComplaintStatusRequestDTO request, String actorEmail);
    
    ComplaintDetailResponseDTO assignToOfficer(UUID complaintId, AssignComplaintRequestDTO request, String actorEmail);
}
