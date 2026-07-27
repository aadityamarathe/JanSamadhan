package com.jansamadhan.service.impl;

import com.jansamadhan.complaint.ComplaintStateMachine;
import com.jansamadhan.dto.mapper.FeedbackMapper;
import com.jansamadhan.dto.request.FeedbackRequestDTO;
import com.jansamadhan.dto.response.FeedbackResponseDTO;
import com.jansamadhan.entity.Complaint;
import com.jansamadhan.entity.ComplaintHistory;
import com.jansamadhan.entity.Feedback;
import com.jansamadhan.entity.User;
import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.exception.ResourceNotFoundException;
import com.jansamadhan.repository.ComplaintHistoryRepository;
import com.jansamadhan.repository.ComplaintRepository;
import com.jansamadhan.repository.FeedbackRepository;
import com.jansamadhan.repository.UserRepository;
import com.jansamadhan.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final ComplaintRepository complaintRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final ComplaintHistoryRepository historyRepository;
    private final ComplaintStateMachine stateMachine;
    private final FeedbackMapper feedbackMapper;

    @Override
    @Transactional
    public FeedbackResponseDTO submitFeedback(UUID complaintId, FeedbackRequestDTO request, UUID citizenId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        if (!complaint.getCitizen().getId().equals(citizenId)) {
            throw new IllegalArgumentException("You can only submit feedback for your own complaints");
        }

        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new IllegalStateException("Feedback can only be submitted for RESOLVED complaints");
        }
        
        if (feedbackRepository.existsByComplaintId(complaintId)) {
            throw new IllegalStateException("Feedback has already been submitted for this complaint");
        }

        User citizen = userRepository.findById(citizenId)
                .orElseThrow(() -> new ResourceNotFoundException("Citizen not found"));

        Feedback feedback = new Feedback();
        feedback.setComplaint(complaint);
        feedback.setCitizen(citizen);
        feedback.setComment(request.getComment());
        // Assume Feedback entity handles Rating (either via @Embedded or association)
        // feedback.getRating().setScore(request.getRating()); 
        
        feedback = feedbackRepository.save(feedback);
        // complaint.setFeedback is not needed because Feedback owns the mapping

        // Transition to CLOSED
        stateMachine.validateTransition(complaint.getStatus(), ComplaintStatus.CLOSED);
        ComplaintStatus oldStatus = complaint.getStatus();
        complaint.setStatus(ComplaintStatus.CLOSED);
        complaintRepository.save(complaint);
        
        ComplaintHistory history = new ComplaintHistory();
        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus(ComplaintStatus.CLOSED);
        history.setChangedBy(citizen.getEmail());
        history.setChangedAt(Instant.now());
        history.setRemarks("Complaint closed after feedback submission");
        historyRepository.save(history);

        return feedbackMapper.toDto(feedback);
    }
}
