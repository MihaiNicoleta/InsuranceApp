package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.dashboard.AdminDashboardResponseDTO;

public interface IAdminDashboardService {
    AdminDashboardResponseDTO getDashboard();
}