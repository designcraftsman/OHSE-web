package com.ohse.OSHapp.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDTO {
    private Long id;
    private String type;
    private String status;
    private LocalDateTime requestedDate;
    private LocalDateTime scheduledTime;
    private String reason;
    private String priority;
    private boolean isUrgent;
    
    // Employee info (avoiding circular reference)
    private Long employeeId;
    private String employeeFirstName;
    private String employeeLastName;
    private String employeeEmail;
    
    public static AppointmentDTO fromAppointment(Appointment appointment) {
        AppointmentDTO dto = AppointmentDTO.builder()
                .id(appointment.getId())
                .type(appointment.getType().getDisplayName())
                .status(appointment.getStatus().getDisplayName())
                .requestedDate(appointment.getRequestedDate())
                .scheduledTime(appointment.getScheduledTime())
                .reason(appointment.getReason())
                .priority(appointment.getPriority().getDisplayName())
                .isUrgent(appointment.getPriority() == Appointment.Priority.URGENT)
                .build();
        
        // Add employee info if available
        if (appointment.getEmployee() != null) {
            dto.setEmployeeId(appointment.getEmployee().getId());
            dto.setEmployeeFirstName(appointment.getEmployee().getFirstName());
            dto.setEmployeeLastName(appointment.getEmployee().getLastName());
            if (appointment.getEmployee().getUser() != null) {
                dto.setEmployeeEmail(appointment.getEmployee().getUser().getEmail());
            }
        }
        
        return dto;
    }
} 