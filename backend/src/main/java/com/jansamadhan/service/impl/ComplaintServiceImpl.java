package com.jansamadhan.service.impl;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.complaint.ComplaintStateMachine;
import com.jansamadhan.complaint.TrackingCodeGenerator;
import com.jansamadhan.dto.mapper.ComplaintMapper;
import com.jansamadhan.dto.request.AssignComplaintRequestDTO;
import com.jansamadhan.dto.request.CreateComplaintRequestDTO;
import com.jansamadhan.dto.request.UpdateComplaintStatusRequestDTO;
import com.jansamadhan.dto.response.ComplaintDetailResponseDTO;
import com.jansamadhan.dto.response.ComplaintListResponseDTO;
import com.jansamadhan.entity.*;
import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.enums.Priority;
import com.jansamadhan.exception.ResourceNotFoundException;
import com.jansamadhan.fileupload.FileUploadService;
import com.jansamadhan.repository.*;
import com.jansamadhan.repository.OfficerRepository;
import com.jansamadhan.service.ComplaintService;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ComplaintStateMachine stateMachine;
    private final TrackingCodeGenerator trackingCodeGenerator;
    private final ComplaintMapper complaintMapper;
    private final FileUploadService fileUploadService;
    private final ComplaintHistoryRepository complaintHistoryRepository;
    private final ComplaintAssignmentRepository assignmentRepository;
    private final OfficerRepository officerRepository;

    @Override
    @Transactional
    public ComplaintDetailResponseDTO createComplaint(CreateComplaintRequestDTO request, List<MultipartFile> images, UUID citizenId) {
        log.info("Creating complaint for citizen {}", citizenId);
        
        User citizen = userRepository.findById(citizenId)
                .orElseThrow(() -> new ResourceNotFoundException("Citizen not found"));
        
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Complaint complaint = complaintMapper.toEntity(request);
        complaint.setCitizen(citizen);
        complaint.setCategory(category);
        complaint.setStatus(ComplaintStatus.SUBMITTED);
        complaint.setTrackingCode(trackingCodeGenerator.generateTrackingCode());
        
        // Location mapping omitted for brevity, assuming entity setters
        // location = new Location(...)
        // complaint.setLocation(location);
        
        complaint = complaintRepository.save(complaint);
        
        // Handle images
        if (images != null && !images.isEmpty()) {
            List<ComplaintImage> complaintImages = new ArrayList<>();
            List<String> paths = fileUploadService.uploadMultipleFiles(images, "complaints/" + complaint.getTrackingCode());
            for (int i = 0; i < images.size(); i++) {
                ComplaintImage img = new ComplaintImage();
                img.setComplaint(complaint);
                img.setUrl(paths.get(i));
                img.setOriginalFileName(images.get(i).getOriginalFilename());
                img.setUploadedAt(Instant.now());
                complaintImages.add(img);
            }
            complaint.setImages(complaintImages);
        }
        
        // History
        ComplaintHistory history = new ComplaintHistory();
        history.setComplaint(complaint);
        history.setOldStatus(null);
        history.setNewStatus(ComplaintStatus.SUBMITTED);
        history.setChangedBy(citizen.getEmail());
        history.setChangedAt(Instant.now());
        history.setRemarks("Complaint submitted");
        complaintHistoryRepository.save(history);
        
        ComplaintDetailResponseDTO dto = complaintMapper.toDetailDto(complaint);
        dto.setAllowedNextStatuses(stateMachine.getNextStates(complaint.getStatus()).stream()
                .map(Enum::name)
                .collect(Collectors.toSet()));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintDetailResponseDTO getComplaintById(UUID id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        return mapToDetailDtoWithAllowedStates(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintDetailResponseDTO getComplaintByTrackingCode(String trackingCode) {
        Complaint complaint = complaintRepository.findByTrackingCode(trackingCode)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        return mapToDetailDtoWithAllowedStates(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ComplaintListResponseDTO> getMyComplaints(UUID citizenId, Pageable pageable) {
        Specification<Complaint> spec = ComplaintSpecification.combine(
            List.of(ComplaintSpecification.belongsToCitizen(citizenId))
        );
        Page<Complaint> page = complaintRepository.findAll(spec, pageable);
        return toPagedResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ComplaintListResponseDTO> getFilteredComplaints(
            ComplaintStatus status, Long categoryId, Long wardId, Long departmentId,
            Priority priority, Instant from, Instant to, Pageable pageable) {
            
        Specification<Complaint> spec = ComplaintSpecification.combine(List.of(
            ComplaintSpecification.hasStatus(status),
            ComplaintSpecification.hasCategoryId(categoryId),
            ComplaintSpecification.hasWardId(wardId),
            ComplaintSpecification.hasDepartmentId(departmentId),
            ComplaintSpecification.hasPriority(priority),
            ComplaintSpecification.createdAfter(from),
            ComplaintSpecification.createdBefore(to)
        ));
        
        Page<Complaint> page = complaintRepository.findAll(spec, pageable);
        return toPagedResponse(page);
    }

    @Override
    @Transactional
    public ComplaintDetailResponseDTO updateStatus(UUID complaintId, UpdateComplaintStatusRequestDTO request, String actorEmail) {
        try {
            Complaint complaint = complaintRepository.findById(complaintId)
                    .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
                    
            stateMachine.validateTransition(complaint.getStatus(), request.getNewStatus());
            
            ComplaintStatus oldStatus = complaint.getStatus();
            complaint.setStatus(request.getNewStatus());
            complaintRepository.save(complaint);
            
            ComplaintHistory history = new ComplaintHistory();
            history.setComplaint(complaint);
            history.setOldStatus(oldStatus);
            history.setNewStatus(request.getNewStatus());
            history.setChangedBy(actorEmail);
            history.setChangedAt(Instant.now());
            history.setRemarks(request.getRemarks());
            complaintHistoryRepository.save(history);
            
            return mapToDetailDtoWithAllowedStates(complaint);
        } catch (OptimisticLockException e) {
            log.error("Optimistic lock exception updating complaint {}", complaintId, e);
            throw new RuntimeException("The complaint was updated by another user. Please refresh and try again.", e);
        }
    }

    @Override
    @Transactional
    public ComplaintDetailResponseDTO assignToOfficer(UUID complaintId, AssignComplaintRequestDTO request, String actorEmail) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
                
        Officer officer = officerRepository.findById(request.getOfficerId())
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));
                
        // Close current assignment if any
        ComplaintAssignment current = assignmentRepository.findByComplaintIdAndUnassignedAtIsNull(complaintId).stream().findFirst().orElse(null);
        if (current != null) {
            current.setUnassignedAt(Instant.now());
            assignmentRepository.save(current);
        }
        
        ComplaintAssignment newAssignment = new ComplaintAssignment();
        newAssignment.setComplaint(complaint);
        newAssignment.setOfficer(officer);
        newAssignment.setAssignedAt(Instant.now());
        newAssignment.setRemarks(request.getRemarks());
        assignmentRepository.save(newAssignment);
        
        // Transition state if needed
        if (stateMachine.isValidTransition(complaint.getStatus(), ComplaintStatus.OFFICER_ASSIGNED)) {
            updateStatus(complaintId, new UpdateComplaintStatusRequestDTO(ComplaintStatus.OFFICER_ASSIGNED, "Assigned to " + officer.getUser().getFullName()), actorEmail);
        }
        
        complaint.getAssignments().add(newAssignment);
        return mapToDetailDtoWithAllowedStates(complaint);
    }
    
    private ComplaintDetailResponseDTO mapToDetailDtoWithAllowedStates(Complaint complaint) {
        ComplaintDetailResponseDTO dto = complaintMapper.toDetailDto(complaint);
        dto.setAllowedNextStatuses(stateMachine.getNextStates(complaint.getStatus()).stream()
                .map(Enum::name)
                .collect(Collectors.toSet()));
        return dto;
    }
    
    private PagedResponse<ComplaintListResponseDTO> toPagedResponse(Page<Complaint> page) {
        List<ComplaintListResponseDTO> content = page.getContent().stream()
                .map(complaintMapper::toListDto)
                .collect(Collectors.toList());
                
        return PagedResponse.<ComplaintListResponseDTO>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .empty(page.isEmpty())
                .build();
    }
}
