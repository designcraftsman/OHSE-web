package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.MedicalVisitRequest;
import com.ohse.OSHapp.model.MedicalVisitRequestDTO;
import com.ohse.OSHapp.model.CreateMedicalVisitRequestDTO;
import com.ohse.OSHapp.model.ProposeSlotDTO;
import com.ohse.OSHapp.model.ConfirmRequestDTO;
import com.ohse.OSHapp.model.enums.MedicalVisitStatus;
import com.ohse.OSHapp.model.MedicalVisitRequestWithCertificatesDTO;

import java.util.List;

public interface MedicalVisitRequestService {

    MedicalVisitRequestDTO createRequest(CreateMedicalVisitRequestDTO requestDTO, Long employeeId);

    MedicalVisitRequestDTO getRequestById(Long requestId);

    List<MedicalVisitRequestDTO> getRequestsByEmployee(Long employeeId);

    List<MedicalVisitRequestDTO> getPendingRequests();

    List<MedicalVisitRequestDTO> getRequestsByStatus(MedicalVisitStatus status);

    MedicalVisitRequestDTO proposeSlot(Long requestId, ProposeSlotDTO proposalDTO);

    MedicalVisitRequestDTO confirmRequest(Long requestId, ConfirmRequestDTO confirmationDTO);

    MedicalVisitRequestDTO rejectProposal(Long requestId, String reason);
    
    // Fix existing EMBAUCHE visits that are in PROPOSED status
    void fixExistingEmbaucheVisits();

    // Removed updateHasMedicalCertificates method to avoid circular dependency

    MedicalVisitRequestDTO acceptProposal(Long requestId);

    MedicalVisitRequestDTO cancelRequest(Long requestId, String reason);

    MedicalVisitRequestDTO assignMedicalStaff(Long requestId, Long nurseId, Long doctorId);

    List<MedicalVisitRequestDTO> getRequestsByMedicalStaff(Long nurseId, Long doctorId);

    long getRequestCountByStatus(MedicalVisitStatus status);

    // Check if employee has active requests
    boolean hasActiveRequests(Long employeeId);

    // Get active requests for an employee
    List<MedicalVisitRequestDTO> getActiveRequestsByEmployee(Long employeeId);

    // Delete all requests for an employee (for development/testing)
    void deleteAllRequestsForEmployee(Long employeeId);

    List<MedicalVisitRequestDTO> getAllRequests();
    
    // Get visit request with medical certificates (for REPRISE visits)
    MedicalVisitRequestWithCertificatesDTO getRequestWithCertificates(Long requestId);
    
    // Get all REPRISE visit requests with certificates
    List<MedicalVisitRequestWithCertificatesDTO> getRepriseRequestsWithCertificates();
} 