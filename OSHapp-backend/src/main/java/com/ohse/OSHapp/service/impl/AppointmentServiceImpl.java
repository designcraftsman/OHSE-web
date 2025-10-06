package com.ohse.OSHapp.service.impl;

import com.ohse.OSHapp.model.Appointment;
import com.ohse.OSHapp.model.User;
import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.repository.AppointmentRepository;
import com.ohse.OSHapp.repository.UserRepository;
import com.ohse.OSHapp.repository.EmployeeRepository;
import com.ohse.OSHapp.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));
    }

    @Override
    @Transactional
    public Appointment createAppointment(Appointment appointment, String username) {
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Employee employee = employeeRepository.findByUserEmail(username)
            .orElseThrow(() -> new RuntimeException("Employee profile not found"));
        
        appointment.setEmployee(employee);
        appointment.setCreatedBy(user);
        appointment.setStatus(Appointment.AppointmentStatus.REQUESTED);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment updateAppointmentStatus(Long id, Appointment.AppointmentStatus status, String username) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(status);
        
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        appointment.setUpdatedBy(user);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment proposeAppointmentSlot(Long id, LocalDateTime proposedDate, String comments, String username) {
        Appointment appointment = getAppointmentById(id);
        appointment.setProposedDate(proposedDate);
        appointment.setStatus(Appointment.AppointmentStatus.PROPOSED);
        
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        appointment.setUpdatedBy(user);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment confirmAppointment(Long id, String username) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(Appointment.AppointmentStatus.CONFIRMED);
        appointment.setScheduledTime(appointment.getProposedDate() != null ? 
            appointment.getProposedDate() : appointment.getRequestedDate());
        
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        appointment.setUpdatedBy(user);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment cancelAppointment(Long id, String reason, String username) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(reason);
        
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        appointment.setUpdatedBy(user);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment rescheduleAppointment(Long id, LocalDateTime newDate, String reason, String username) {
        Appointment appointment = getAppointmentById(id);
        appointment.setRequestedDate(newDate);
        appointment.setRescheduleReason(reason);
        appointment.setStatus(Appointment.AppointmentStatus.REQUESTED);
        
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        appointment.setUpdatedBy(user);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment addComment(Long id, String comment, String username) {
        // This would need a separate comment entity and service
        // For now, just return the appointment
        return getAppointmentById(id);
    }

    @Override
    public Page<Appointment> getMyAppointments(String username, Pageable pageable) {
        return appointmentRepository.findByEmployeeUserEmail(username, pageable);
    }

    @Override
    public List<Appointment> getAppointmentsForEmployee(Long employeeId) {
        return appointmentRepository.findByEmployeeId(employeeId);
    }

    @Override
    public List<Appointment> getPendingAppointments(String username) {
        return appointmentRepository.findPendingByNurseEmail(username);
    }

    @Override
    public List<Appointment> getTodayAppointments(String username) {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return appointmentRepository.findByScheduledTimeBetween(startOfDay, endOfDay);
    }

    @Override
    public Map<String, Object> getAppointmentStats(String username) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", appointmentRepository.countAll());
        stats.put("pending", appointmentRepository.countPending());
        stats.put("today", appointmentRepository.countToday(
            LocalDateTime.now().withHour(0).withMinute(0).withSecond(0),
            LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).plusDays(1)
        ));
        return stats;
    }

    @Override
    @Transactional
    public void deleteAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }

    @Override
    public Long getCurrentEmployeeId() {
        // This would need to be implemented based on the current user context
        return 1L; // Placeholder
    }

    @Override
    public long getTotalAppointments() {
        return appointmentRepository.countAll();
    }

    @Override
    public long getPendingAppointmentsCount() {
        return appointmentRepository.countPending();
    }

    @Override
    public long getTodayAppointmentsCount() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return appointmentRepository.countToday(startOfDay, endOfDay);
    }
} 