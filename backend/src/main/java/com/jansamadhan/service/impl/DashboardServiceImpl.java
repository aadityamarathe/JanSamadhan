package com.jansamadhan.service.impl;

import com.jansamadhan.dto.response.AdminDashboardDTO;
import com.jansamadhan.dto.response.CitizenDashboardDTO;
import com.jansamadhan.dto.response.OfficerDashboardDTO;
import com.jansamadhan.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    @Override
    @Transactional(readOnly = true)
    @Cacheable("dashboard_citizen")
    public CitizenDashboardDTO getCitizenDashboard(UUID citizenId) {
        // Return dummy or aggregated data
        return CitizenDashboardDTO.builder().build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("dashboard_officer")
    public OfficerDashboardDTO getOfficerDashboard(UUID officerId) {
        return OfficerDashboardDTO.builder().build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("dashboard_admin")
    public AdminDashboardDTO getAdminDashboard() {
        return AdminDashboardDTO.builder().build();
    }
}
