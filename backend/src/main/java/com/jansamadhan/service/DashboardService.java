package com.jansamadhan.service;

import com.jansamadhan.dto.response.AdminDashboardDTO;
import com.jansamadhan.dto.response.CitizenDashboardDTO;
import com.jansamadhan.dto.response.OfficerDashboardDTO;

import java.util.UUID;

public interface DashboardService {
    CitizenDashboardDTO getCitizenDashboard(UUID citizenId);
    OfficerDashboardDTO getOfficerDashboard(UUID officerId);
    AdminDashboardDTO getAdminDashboard();
}
