package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AppointmentService {
    
    List<Appointment> getAllAppointments();
    
    Appointment getAppointmentById(Long id);
    
    Appointment createAppointment(Appointment appointment, String username);
    
    Appointment updateAppointmentStatus(Long id, Appointment.AppointmentStatus status, String username);
    
    Appointment proposeAppointmentSlot(Long id, LocalDateTime proposedDate, String comments, String username);
    
    Appointment confirmAppointment(Long id, String username);
    
    Appointment cancelAppointment(Long id, String reason, String username);
    
    Appointment rescheduleAppointment(Long id, LocalDateTime newDate, String reason, String username);
    
    Appointment addComment(Long id, String comment, String username);
    
    Page<Appointment> getMyAppointments(String username, Pageable pageable);
    
    List<Appointment> getAppointmentsForEmployee(Long employeeId);
    
    List<Appointment> getPendingAppointments(String username);
    
    List<Appointment> getTodayAppointments(String username);
    
    Map<String, Object> getAppointmentStats(String username);
    
    void deleteAppointment(Long id);
    
    Long getCurrentEmployeeId();
    
    long getTotalAppointments();
    
    long getPendingAppointmentsCount();
    
    long getTodayAppointmentsCount();
} 