package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.model.Appointment;
import com.ohse.OSHapp.service.AppointmentService;
import com.ohse.OSHapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final NotificationService notificationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RH', 'NURSE', 'DOCTOR')")
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH', 'NURSE', 'DOCTOR') or #employeeId == @appointmentService.getCurrentEmployeeId()")
    public ResponseEntity<List<Appointment>> getAppointmentsForEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsForEmployee(employeeId));
    }

    @GetMapping("/my-appointments")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<Page<Appointment>> getMyAppointments(Pageable pageable, Authentication authentication) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(authentication.getName(), pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH', 'NURSE', 'DOCTOR', 'EMPLOYEE')")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'DOCTOR', 'NURSE', 'RH', 'ADMIN')")
    public ResponseEntity<Appointment> createAppointment(@RequestBody Appointment appointment, Authentication authentication) {
        Appointment createdAppointment = appointmentService.createAppointment(appointment, authentication.getName());
        return new ResponseEntity<>(createdAppointment, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/propose-slot")
    @PreAuthorize("hasAnyRole('NURSE', 'DOCTOR')")
    public ResponseEntity<Appointment> proposeAppointmentSlot(
            @PathVariable Long id, 
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        LocalDateTime proposedDate = LocalDateTime.parse((String) request.get("proposedDate"));
        String comments = (String) request.get("comments");
        
        Appointment updatedAppointment = appointmentService.proposeAppointmentSlot(id, proposedDate, comments, authentication.getName());
        return ResponseEntity.ok(updatedAppointment);
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('NURSE', 'DOCTOR', 'EMPLOYEE')")
    public ResponseEntity<Appointment> confirmAppointment(@PathVariable Long id, Authentication authentication) {
        Appointment confirmedAppointment = appointmentService.confirmAppointment(id, authentication.getName());
        return ResponseEntity.ok(confirmedAppointment);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH', 'NURSE', 'DOCTOR', 'EMPLOYEE')")
    public ResponseEntity<Appointment> updateAppointmentStatus(
            @PathVariable Long id, 
            @RequestParam("status") String status,
            Authentication authentication) {
        Appointment.AppointmentStatus newStatus = Appointment.AppointmentStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(appointmentService.updateAppointmentStatus(id, newStatus, authentication.getName()));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN', 'RH', 'NURSE', 'DOCTOR')")
    public ResponseEntity<Appointment> cancelAppointment(
            @PathVariable Long id, 
            @RequestBody Map<String, String> request,
            Authentication authentication) {
        String reason = request.get("reason");
        Appointment updatedAppointment = appointmentService.cancelAppointment(id, reason, authentication.getName());
        return ResponseEntity.ok(updatedAppointment);
    }

    @PostMapping("/{id}/reschedule")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<Appointment> rescheduleAppointment(
            @PathVariable Long id, 
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        LocalDateTime newDate = LocalDateTime.parse((String) request.get("newDate"));
        String reason = (String) request.get("reason");
        Appointment updatedAppointment = appointmentService.rescheduleAppointment(id, newDate, reason, authentication.getName());
        return ResponseEntity.ok(updatedAppointment);
    }

    @PostMapping("/{id}/comments")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH', 'NURSE', 'DOCTOR', 'EMPLOYEE')")
    public ResponseEntity<Appointment> addCommentToAppointment(
            @PathVariable Long id, 
            @RequestBody Map<String, String> request,
            Authentication authentication) {
        String comment = request.get("comment");
        return ResponseEntity.ok(appointmentService.addComment(id, comment, authentication.getName()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('NURSE', 'DOCTOR')")
    public ResponseEntity<List<Appointment>> getPendingAppointments(Authentication authentication) {
        return ResponseEntity.ok(appointmentService.getPendingAppointments(authentication.getName()));
    }

    @GetMapping("/today")
    @PreAuthorize("hasAnyRole('NURSE', 'DOCTOR')")
    public ResponseEntity<List<Appointment>> getTodayAppointments(Authentication authentication) {
        return ResponseEntity.ok(appointmentService.getTodayAppointments(authentication.getName()));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'RH', 'NURSE', 'DOCTOR')")
    public ResponseEntity<Map<String, Object>> getAppointmentStats(Authentication authentication) {
        return ResponseEntity.ok(appointmentService.getAppointmentStats(authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }
} 