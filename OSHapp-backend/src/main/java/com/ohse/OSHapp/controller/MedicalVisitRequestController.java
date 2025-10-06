package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.model.*;
import com.ohse.OSHapp.model.enums.MedicalVisitStatus;
import com.ohse.OSHapp.repository.EmployeeRepository;
import com.ohse.OSHapp.repository.UserRepository;
import com.ohse.OSHapp.service.MedicalVisitRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/medical-visits")
@RequiredArgsConstructor
@Slf4j
public class MedicalVisitRequestController {

    private final MedicalVisitRequestService medicalVisitRequestService;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('SALARIE','INFIRMIER','MEDECIN','RH','ADMIN')")
    public ResponseEntity<MedicalVisitRequestDTO> createRequest(
            @RequestBody CreateMedicalVisitRequestDTO requestDTO,
            @RequestParam Long employeeId) {
        try {
            MedicalVisitRequestDTO createdRequest = medicalVisitRequestService.createRequest(requestDTO, employeeId);
            return ResponseEntity.ok(createdRequest);
        } catch (RuntimeException e) {
            log.error("Error creating medical visit request: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        } catch (Exception e) {
            log.error("Error creating medical visit request", e);
            throw new RuntimeException("Une erreur inattendue s'est produite");
        }
    }

    @GetMapping("/{requestId}")
    @PreAuthorize("hasAnyRole('SALARIE', 'INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<MedicalVisitRequestDTO> getRequestById(@PathVariable Long requestId) {
        try {
            MedicalVisitRequestDTO request = medicalVisitRequestService.getRequestById(requestId);
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            log.error("Error getting medical visit request", e);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SALARIE', 'INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<List<MedicalVisitRequestDTO>> getRequestsByEmployee(@PathVariable Long employeeId) {
        try {
            List<MedicalVisitRequestDTO> requests = medicalVisitRequestService.getRequestsByEmployee(employeeId);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting medical visit requests by employee", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<List<MedicalVisitRequestDTO>> getPendingRequests() {
        try {
            List<MedicalVisitRequestDTO> requests = medicalVisitRequestService.getPendingRequests();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting pending medical visit requests", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<List<MedicalVisitRequestDTO>> getRequestsByStatus(@PathVariable MedicalVisitStatus status) {
        try {
            List<MedicalVisitRequestDTO> requests = medicalVisitRequestService.getRequestsByStatus(status);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting medical visit requests by status", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{requestId}/propose")
    @PreAuthorize("hasAnyRole('SALARIE', 'INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<MedicalVisitRequestDTO> proposeSlot(
            @PathVariable Long requestId,
            @RequestBody ProposeSlotDTO proposalDTO) {
        try {
            MedicalVisitRequestDTO updatedRequest = medicalVisitRequestService.proposeSlot(requestId, proposalDTO);
            return ResponseEntity.ok(updatedRequest);
        } catch (Exception e) {
            log.error("Error proposing slot for medical visit request", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{requestId}/confirm")
    @PreAuthorize("hasAnyRole('INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<MedicalVisitRequestDTO> confirmRequest(
            @PathVariable Long requestId,
            @RequestBody ConfirmRequestDTO confirmationDTO) {
        try {
            MedicalVisitRequestDTO updatedRequest = medicalVisitRequestService.confirmRequest(requestId, confirmationDTO);
            return ResponseEntity.ok(updatedRequest);
        } catch (Exception e) {
            log.error("Error confirming medical visit request", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('SALARIE')")
    public ResponseEntity<MedicalVisitRequestDTO> rejectProposal(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> request) {
        try {
            String reason = request.get("reason");
            MedicalVisitRequestDTO updatedRequest = medicalVisitRequestService.rejectProposal(requestId, reason);
            return ResponseEntity.ok(updatedRequest);
        } catch (Exception e) {
            log.error("Error rejecting proposal for medical visit request", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/fix-embauche-visits")
    public ResponseEntity<Map<String, Object>> fixExistingEmbaucheVisits() {
        try {
            medicalVisitRequestService.fixExistingEmbaucheVisits();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Existing EMBAUCHE visits have been fixed");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fixing existing EMBAUCHE visits", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error fixing EMBAUCHE visits: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{requestId}/accept")
    @PreAuthorize("hasRole('SALARIE')")
    public ResponseEntity<MedicalVisitRequestDTO> acceptProposal(@PathVariable Long requestId) {
        try {
            MedicalVisitRequestDTO updatedRequest = medicalVisitRequestService.acceptProposal(requestId);
            return ResponseEntity.ok(updatedRequest);
        } catch (Exception e) {
            log.error("Error accepting proposal for medical visit request", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{requestId}/cancel")
    @PreAuthorize("hasAnyRole('SALARIE', 'INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<MedicalVisitRequestDTO> cancelRequest(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> request) {
        try {
            String reason = request.get("reason");
            MedicalVisitRequestDTO updatedRequest = medicalVisitRequestService.cancelRequest(requestId, reason);
            return ResponseEntity.ok(updatedRequest);
        } catch (Exception e) {
            log.error("Error cancelling medical visit request", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{requestId}/assign")
    @PreAuthorize("hasAnyRole('HSE', 'RH', 'ADMIN')")
    public ResponseEntity<MedicalVisitRequestDTO> assignMedicalStaff(
            @PathVariable Long requestId,
            @RequestBody Map<String, Long> assignment) {
        try {
            Long nurseId = assignment.get("nurseId");
            Long doctorId = assignment.get("doctorId");
            MedicalVisitRequestDTO updatedRequest = medicalVisitRequestService.assignMedicalStaff(requestId, nurseId, doctorId);
            return ResponseEntity.ok(updatedRequest);
        } catch (Exception e) {
            log.error("Error assigning medical staff to request", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/medical-staff")
    @PreAuthorize("hasAnyRole('INFIRMIER', 'MEDECIN')")
    public ResponseEntity<List<MedicalVisitRequestDTO>> getRequestsByMedicalStaff(
            @RequestParam(required = false) Long nurseId,
            @RequestParam(required = false) Long doctorId) {
        try {
            List<MedicalVisitRequestDTO> requests = medicalVisitRequestService.getRequestsByMedicalStaff(nurseId, doctorId);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting medical visit requests by medical staff", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/stats/count")
    @PreAuthorize("hasAnyRole('INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<Map<MedicalVisitStatus, Long>> getRequestCounts() {
        try {
            Map<MedicalVisitStatus, Long> counts = Map.of(
                MedicalVisitStatus.PENDING, medicalVisitRequestService.getRequestCountByStatus(MedicalVisitStatus.PENDING),
                MedicalVisitStatus.PROPOSED, medicalVisitRequestService.getRequestCountByStatus(MedicalVisitStatus.PROPOSED),
                MedicalVisitStatus.CONFIRMED, medicalVisitRequestService.getRequestCountByStatus(MedicalVisitStatus.CONFIRMED),
                MedicalVisitStatus.CANCELLED, medicalVisitRequestService.getRequestCountByStatus(MedicalVisitStatus.CANCELLED)
            );
            return ResponseEntity.ok(counts);
        } catch (Exception e) {
            log.error("Error getting medical visit request counts", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/employee/{employeeId}/active")
    @PreAuthorize("hasAnyRole('SALARIE', 'INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> checkActiveRequests(@PathVariable Long employeeId) {
        try {
            boolean hasActiveRequests = medicalVisitRequestService.hasActiveRequests(employeeId);
            List<MedicalVisitRequestDTO> activeRequests = medicalVisitRequestService.getActiveRequestsByEmployee(employeeId);
            
            Map<String, Object> response = Map.of(
                "hasActiveRequests", hasActiveRequests,
                "activeRequests", activeRequests
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error checking active requests for employee", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/employee/{employeeId}/reset")
    @PreAuthorize("hasRole('SALARIE')")
    public ResponseEntity<Map<String, String>> resetEmployeeRequests(@PathVariable Long employeeId) {
        try {
            medicalVisitRequestService.deleteAllRequestsForEmployee(employeeId);
            Map<String, String> response = Map.of(
                "message", "Toutes les demandes de visite médicale ont été supprimées avec succès."
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error resetting medical visit requests for employee", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/reprise-with-certificates")
    @PreAuthorize("hasAnyRole('INFIRMIER_ST', 'MEDECIN_TRAVAIL', 'RESP_RH', 'ADMIN')")
    public ResponseEntity<List<MedicalVisitRequestWithCertificatesDTO>> getRepriseRequestsWithCertificates() {
        try {
            List<MedicalVisitRequestWithCertificatesDTO> requests = medicalVisitRequestService.getRepriseRequestsWithCertificates();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting REPRISE requests with certificates", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{requestId}/with-certificates")
    @PreAuthorize("hasAnyRole('INFIRMIER_ST', 'MEDECIN_TRAVAIL', 'RESP_RH', 'ADMIN')")
    public ResponseEntity<MedicalVisitRequestWithCertificatesDTO> getRequestWithCertificates(@PathVariable Long requestId) {
        try {
            MedicalVisitRequestWithCertificatesDTO request = medicalVisitRequestService.getRequestWithCertificates(requestId);
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            log.error("Error getting medical visit request with certificates", e);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('INFIRMIER', 'MEDECIN', 'HSE', 'RH', 'ADMIN')")
    public ResponseEntity<List<MedicalVisitRequestDTO>> getAllRequests() {
        try {
            List<MedicalVisitRequestDTO> requests = medicalVisitRequestService.getAllRequests();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            log.error("Error getting all medical visit requests", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/current-user/employee")
    @PreAuthorize("hasRole('SALARIE')")
    public ResponseEntity<Map<String, Object>> getCurrentUserEmployeeInfo() {
        try {
            // Get the current user's email from the JWT token
            String userEmail = getCurrentUserEmail();
            if (userEmail == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Could not determine current user email"));
            }
            
            // Find user first, then employee
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found for email: " + userEmail));
            
            Employee employee = employeeRepository.findByUserEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("Employee not found for email: " + userEmail));
            
            return ResponseEntity.ok(Map.of(
                "employeeId", employee.getId(),
                "employeeName", employee.getFirstName() + " " + employee.getLastName(),
                "department", employee.getDepartment(),
                "email", userEmail
            ));
        } catch (Exception e) {
            log.error("Error getting current user employee info", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    private String getCurrentUserEmail() {
        // This method should extract the email from the JWT token
        try {
            // Get the current authentication
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
                Jwt jwt = (Jwt) authentication.getPrincipal();
                // Try to get email from JWT claims
                String email = jwt.getClaimAsString("email");
                if (email != null) {
                    return email;
                }
                // Fallback to preferred_username if email is not available
                String username = jwt.getClaimAsString("preferred_username");
                if (username != null) {
                    log.info("Using username as email fallback: {}", username);
                    return username;
                }
            }
        } catch (Exception e) {
            log.error("Error extracting email from JWT", e);
        }
        return null;
    }
} 