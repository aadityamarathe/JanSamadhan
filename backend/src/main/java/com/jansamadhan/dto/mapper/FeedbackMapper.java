package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.response.FeedbackResponseDTO;
import com.jansamadhan.entity.Feedback;
import org.springframework.stereotype.Component;

@Component
public class FeedbackMapper {
    public FeedbackResponseDTO toDto(Feedback feedback) {
        if (feedback == null) {
            return null;
        }
        return FeedbackResponseDTO.builder()
                .id(feedback.getId())
                .citizenName(feedback.getCitizen() != null ? feedback.getCitizen().getFullName() : null)
                .rating(feedback.getRating() != null ? feedback.getRating().getScore() : null)
                .comment(feedback.getComment())
                .build();
    }
}
