package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.model.MedicalCertificate;
import com.ohse.OSHapp.service.MedicalCertificateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medical-certificates")
@RequiredArgsConstructor
@Slf4j
public class MedicalCertificateController {
    
    private final MedicalCertificateService medicalCertificateService;
    
    @PostMapping("/upload")
    @PreAuthorize("hasRole('RESP_RH')")
    public ResponseEntity<MedicalCertificate> uploadCertificate(
            @RequestParam("file") MultipartFile file,
            @RequestParam("visitRequestId") Long visitRequestId,
            @RequestParam("employeeId") Long employeeId,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "certificateType", defaultValue = "CERTIFICAT_MEDICAL") String certificateType) {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String uploadedBy = authentication.getName();
            String uploaderEmail = authentication.getName(); // Assuming email is the principal
            String uploaderRole = "RESP_RH";
            
            MedicalCertificate certificate = medicalCertificateService.uploadCertificateFile(
                visitRequestId, employeeId, file, description, certificateType, 
                uploadedBy, uploaderEmail, uploaderRole
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(certificate);
            
        } catch (Exception e) {
            log.error("Error uploading medical certificate", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
    
    @GetMapping("/visit/{visitRequestId}")
    @PreAuthorize("hasAnyRole('RESP_RH', 'INFIRMIER_ST', 'MEDECIN_TRAVAIL')")
    public ResponseEntity<List<MedicalCertificate>> getCertificatesByVisitRequest(@PathVariable Long visitRequestId) {
        try {
            List<MedicalCertificate> certificates = medicalCertificateService.getCertificatesByVisitRequest(visitRequestId);
            return ResponseEntity.ok(certificates);
        } catch (Exception e) {
            log.error("Error fetching certificates for visit request: {}", visitRequestId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('RESP_RH', 'INFIRMIER_ST', 'MEDECIN_TRAVAIL')")
    public ResponseEntity<List<MedicalCertificate>> getCertificatesByEmployee(@PathVariable Long employeeId) {
        try {
            List<MedicalCertificate> certificates = medicalCertificateService.getCertificatesByEmployee(employeeId);
            return ResponseEntity.ok(certificates);
        } catch (Exception e) {
            log.error("Error fetching certificates for employee: {}", employeeId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{certificateId}")
    @PreAuthorize("hasAnyRole('RESP_RH', 'INFIRMIER_ST', 'MEDECIN_TRAVAIL')")
    public ResponseEntity<MedicalCertificate> getCertificate(@PathVariable String certificateId) {
        try {
            MedicalCertificate certificate = medicalCertificateService.getCertificateById(certificateId);
            return ResponseEntity.ok(certificate);
        } catch (Exception e) {
            log.error("Error fetching certificate: {}", certificateId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @GetMapping("/{certificateId}/download")
    @PreAuthorize("hasAnyRole('RESP_RH', 'INFIRMIER_ST', 'MEDECIN_TRAVAIL')")
    public ResponseEntity<ByteArrayResource> downloadCertificate(@PathVariable String certificateId) {
        try {
            MedicalCertificate certificate = medicalCertificateService.getCertificateById(certificateId);
            byte[] fileData = medicalCertificateService.getCertificateFile(certificateId);
            
            ByteArrayResource resource = new ByteArrayResource(fileData);
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + certificate.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(certificate.getContentType()))
                .contentLength(fileData.length)
                .body(resource);
                
        } catch (Exception e) {
            log.error("Error downloading certificate: {}", certificateId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @DeleteMapping("/{certificateId}")
    @PreAuthorize("hasRole('RESP_RH')")
    public ResponseEntity<Void> deleteCertificate(@PathVariable String certificateId) {
        try {
            medicalCertificateService.deleteCertificate(certificateId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting certificate: {}", certificateId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/visit/{visitRequestId}")
    @PreAuthorize("hasRole('RESP_RH')")
    public ResponseEntity<Void> deleteCertificatesByVisitRequest(@PathVariable Long visitRequestId) {
        try {
            medicalCertificateService.deleteCertificatesByVisitRequest(visitRequestId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting certificates for visit request: {}", visitRequestId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
