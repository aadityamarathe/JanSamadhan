package com.jansamadhan.service;

import com.jansamadhan.dto.response.ComplaintTrendDTO;

import java.util.List;

public interface AnalyticsService {
    List<ComplaintTrendDTO> getComplaintTrends(int days);
}
