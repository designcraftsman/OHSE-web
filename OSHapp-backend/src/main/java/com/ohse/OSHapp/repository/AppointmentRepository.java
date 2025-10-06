package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    @Query("SELECT a FROM Appointment a WHERE a.employee.user.email = :email")
    Page<Appointment> findByEmployeeUserEmail(@Param("email") String email, Pageable pageable);
    
    @Query("SELECT a FROM Appointment a WHERE a.employee.id = :employeeId")
    List<Appointment> findByEmployeeId(@Param("employeeId") Long employeeId);
    
    @Query("SELECT a FROM Appointment a WHERE a.status = :status")
    List<Appointment> findByStatus(@Param("status") Appointment.AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.nurse.user.email = :email AND a.status IN ('REQUESTED', 'PROPOSED')")
    List<Appointment> findPendingByNurseEmail(@Param("email") String email);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor.user.email = :email AND a.status IN ('REQUESTED', 'PROPOSED')")
    List<Appointment> findPendingByDoctorEmail(@Param("email") String email);
    
    @Query("SELECT a FROM Appointment a WHERE a.scheduledTime >= :startOfDay AND a.scheduledTime < :endOfDay")
    List<Appointment> findByScheduledTimeBetween(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    @Query("SELECT COUNT(a) FROM Appointment a")
    long countAll();
    
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.status IN ('REQUESTED', 'PROPOSED')")
    long countPending();
    
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.scheduledTime >= :startOfDay AND a.scheduledTime < :endOfDay")
    long countToday(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
} 