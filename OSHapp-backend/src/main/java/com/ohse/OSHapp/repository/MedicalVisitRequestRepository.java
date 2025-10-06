package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.MedicalVisitRequest;
import com.ohse.OSHapp.model.enums.MedicalVisitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalVisitRequestRepository extends JpaRepository<MedicalVisitRequest, Long> {

    List<MedicalVisitRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<MedicalVisitRequest> findByStatusOrderByCreatedAtDesc(MedicalVisitStatus status);

    @Query("SELECT mvr FROM MedicalVisitRequest mvr WHERE mvr.assignedNurse.id = :nurseId OR mvr.assignedDoctor.id = :doctorId")
    List<MedicalVisitRequest> findByAssignedMedicalStaff(@Param("nurseId") Long nurseId, @Param("doctorId") Long doctorId);

    @Query("SELECT mvr FROM MedicalVisitRequest mvr WHERE mvr.dateSouhaitee >= :startDate AND mvr.dateSouhaitee <= :endDate")
    List<MedicalVisitRequest> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT mvr FROM MedicalVisitRequest mvr WHERE mvr.employee.department = :department AND mvr.status = :status")
    List<MedicalVisitRequest> findByDepartmentAndStatus(@Param("department") String department, @Param("status") MedicalVisitStatus status);

    @Query("SELECT COUNT(mvr) FROM MedicalVisitRequest mvr WHERE mvr.status = :status")
    long countByStatus(@Param("status") MedicalVisitStatus status);

    // Check for existing active requests for an employee
    @Query("SELECT mvr FROM MedicalVisitRequest mvr WHERE mvr.employee.id = :employeeId AND mvr.status IN ('PENDING', 'PROPOSED') ORDER BY mvr.createdAt DESC")
    List<MedicalVisitRequest> findActiveRequestsByEmployeeId(@Param("employeeId") Long employeeId);

    // Check if employee has any active requests
    @Query("SELECT COUNT(mvr) > 0 FROM MedicalVisitRequest mvr WHERE mvr.employee.id = :employeeId AND mvr.status IN ('PENDING', 'PROPOSED')")
    boolean hasActiveRequests(@Param("employeeId") Long employeeId);

    // Load all requests with Employee and User data properly fetched
    @Query("SELECT DISTINCT mvr FROM MedicalVisitRequest mvr " +
           "JOIN FETCH mvr.employee e " +
           "JOIN FETCH e.user u " +
           "LEFT JOIN FETCH mvr.assignedNurse " +
           "LEFT JOIN FETCH mvr.assignedDoctor " +
           "LEFT JOIN FETCH mvr.previousProposals " +
           "ORDER BY mvr.createdAt DESC")
    List<MedicalVisitRequest> findAllWithEmployeeAndUserData();
    
    // Find EMBAUCHE visits that are in PROPOSED status and need to be fixed
    @Query("SELECT mvr FROM MedicalVisitRequest mvr WHERE mvr.visitType = 'EMBAUCHE' AND mvr.status = 'PROPOSED'")
    List<MedicalVisitRequest> findEmbaucheVisitsWithProposedStatus();
    
    // Find medical visit requests by visit type
    List<MedicalVisitRequest> findByVisitType(com.ohse.OSHapp.model.enums.MedicalVisitType visitType);
    
    // Update hasMedicalCertificates field for a specific visit request
    @Query("UPDATE MedicalVisitRequest mvr SET mvr.hasMedicalCertificates = :hasCertificates WHERE mvr.id = :visitRequestId")
    void updateHasMedicalCertificates(@Param("visitRequestId") Long visitRequestId, @Param("hasCertificates") Boolean hasCertificates);
} 