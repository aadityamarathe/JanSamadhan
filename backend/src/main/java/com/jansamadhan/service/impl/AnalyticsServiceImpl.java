package com.jansamadhan.service.impl;

import com.jansamadhan.dto.response.ComplaintTrendDTO;
import com.jansamadhan.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintTrendDTO> getComplaintTrends(int days) {
        // Pseudo implementation for analytics
        return new ArrayList<>();
    }
}
