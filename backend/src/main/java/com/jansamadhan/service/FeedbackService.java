package com.jansamadhan.service;

import com.jansamadhan.dto.request.FeedbackRequestDTO;
import com.jansamadhan.dto.response.FeedbackResponseDTO;

import java.util.UUID;

public interface FeedbackService {
    FeedbackResponseDTO submitFeedback(UUID complaintId, FeedbackRequestDTO request, UUID citizenId);
}
