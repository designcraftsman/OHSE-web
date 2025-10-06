package com.ohse.OSHapp.service.impl;

import com.ohse.OSHapp.service.AdminDashboardService;
import com.ohse.OSHapp.service.AppointmentService;
import com.ohse.OSHapp.service.UserService;
import com.ohse.OSHapp.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final AppointmentService appointmentService;

    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboardData = new HashMap<>();
        
        dashboardData.put("totalUsers", userService.getTotalUsers());
        dashboardData.put("activeUsers", userService.getActiveUsers());
        dashboardData.put("totalEmployees", employeeService.getTotalEmployees());
        dashboardData.put("totalAppointments", appointmentService.getTotalAppointments());
        dashboardData.put("pendingAppointments", appointmentService.getPendingAppointmentsCount());
        dashboardData.put("todayAppointments", appointmentService.getTodayAppointmentsCount());
        dashboardData.put("keycloakUsers", userService.getTotalUsers()); // Using same as total users for now
        dashboardData.put("systemHealth", "OK"); // Placeholder for system health
        
        return dashboardData;
    }
} 