package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.service.AppointmentService;
import com.ohse.OSHapp.service.UserService;
import com.ohse.OSHapp.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
@RequiredArgsConstructor
@Slf4j
public class TestController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final AppointmentService appointmentService;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "OSHapp Backend is running!");
        response.put("timestamp", System.currentTimeMillis());
        
        // Test basic service calls
        try {
            response.put("totalUsers", userService.getTotalUsers());
            response.put("totalEmployees", employeeService.getTotalEmployees());
            response.put("totalAppointments", appointmentService.getTotalAppointments());
            response.put("services", "All services are working");
        } catch (Exception e) {
            response.put("error", e.getMessage());
            log.error("Health check failed", e);
        }
        
        return ResponseEntity.ok(response);
    }
} 