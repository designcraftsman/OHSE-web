package com.ohse.OSHapp.service.impl;

import com.ohse.OSHapp.model.MedicalCertificate;
import com.ohse.OSHapp.model.MedicalCertificateUploadDTO;
import com.ohse.OSHapp.repository.MedicalCertificateRepository;
import com.ohse.OSHapp.repository.MedicalVisitRequestRepository;
import com.ohse.OSHapp.service.MedicalCertificateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalCertificateServiceImpl implements MedicalCertificateService {
    
    private final MedicalCertificateRepository medicalCertificateRepository;
    private final MedicalVisitRequestRepository medicalVisitRequestRepository;
    
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
        "application/pdf",
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/gif"
    );
    
    @Override
    public MedicalCertificate uploadCertificate(MedicalCertificateUploadDTO uploadDTO, String uploadedBy, String uploaderEmail, String uploaderRole) {
        log.info("Uploading medical certificate for visit request: {}", uploadDTO.getVisitRequestId());
        
        validateUploadData(uploadDTO);
        
        MedicalCertificate certificate = MedicalCertificate.builder()
            .visitRequestId(uploadDTO.getVisitRequestId())
            .employeeId(uploadDTO.getEmployeeId())
            .fileName(generateFileName(uploadDTO.getFileName()))
            .originalFileName(uploadDTO.getFileName())
            .contentType(uploadDTO.getContentType())
            .fileSize(uploadDTO.getFileSize())
            .fileData(uploadDTO.getFileData())
            .uploadedBy(uploadedBy)
            .uploadedAt(LocalDateTime.now())
            .description(uploadDTO.getDescription())
            .certificateType(uploadDTO.getCertificateType())
            .uploaderEmail(uploaderEmail)
            .uploaderRole(uploaderRole)
            .build();
        
        MedicalCertificate savedCertificate = medicalCertificateRepository.save(certificate);
        log.info("Medical certificate uploaded successfully: {}", savedCertificate.getId());
        
        // Update the hasMedicalCertificates field in the visit request
        medicalVisitRequestRepository.updateHasMedicalCertificates(uploadDTO.getVisitRequestId(), true);
        
        return savedCertificate;
    }
    
    @Override
    public MedicalCertificate uploadCertificateFile(Long visitRequestId, Long employeeId, MultipartFile file, String description, String certificateType, String uploadedBy, String uploaderEmail, String uploaderRole) {
        log.info("Uploading medical certificate file for visit request: {}", visitRequestId);
        
        validateFile(file);
        
        try {
            MedicalCertificateUploadDTO uploadDTO = MedicalCertificateUploadDTO.builder()
                .visitRequestId(visitRequestId)
                .employeeId(employeeId)
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .fileData(file.getBytes())
                .description(description)
                .certificateType(certificateType)
                .build();
            
            return uploadCertificate(uploadDTO, uploadedBy, uploaderEmail, uploaderRole);
            
        } catch (IOException e) {
            log.error("Error reading file data", e);
            throw new RuntimeException("Error processing file upload", e);
        }
    }
    
    @Override
    public List<MedicalCertificate> getCertificatesByVisitRequest(Long visitRequestId) {
        log.info("Fetching medical certificates for visit request: {}", visitRequestId);
        return medicalCertificateRepository.findByVisitRequestId(visitRequestId);
    }
    
    @Override
    public List<MedicalCertificate> getCertificatesByEmployee(Long employeeId) {
        log.info("Fetching medical certificates for employee: {}", employeeId);
        return medicalCertificateRepository.findByEmployeeId(employeeId);
    }
    
    @Override
    public MedicalCertificate getCertificateById(String certificateId) {
        log.info("Fetching medical certificate: {}", certificateId);
        return medicalCertificateRepository.findById(certificateId)
            .orElseThrow(() -> new RuntimeException("Medical certificate not found: " + certificateId));
    }
    
    @Override
    public byte[] getCertificateFile(String certificateId) {
        log.info("Fetching certificate file: {}", certificateId);
        MedicalCertificate certificate = getCertificateById(certificateId);
        return certificate.getFileData();
    }
    
    @Override
    public void deleteCertificate(String certificateId) {
        log.info("Deleting medical certificate: {}", certificateId);
        MedicalCertificate certificate = medicalCertificateRepository.findById(certificateId)
            .orElseThrow(() -> new RuntimeException("Medical certificate not found: " + certificateId));
        
        Long visitRequestId = certificate.getVisitRequestId();
        medicalCertificateRepository.deleteById(certificateId);
        
        // Check if this was the last certificate for this visit request
        List<MedicalCertificate> remainingCertificates = medicalCertificateRepository.findByVisitRequestId(visitRequestId);
        if (remainingCertificates.isEmpty()) {
            // Update the hasMedicalCertificates field to false since no certificates remain
            medicalVisitRequestRepository.updateHasMedicalCertificates(visitRequestId, false);
        }
    }
    
    @Override
    public void deleteCertificatesByVisitRequest(Long visitRequestId) {
        log.info("Deleting all certificates for visit request: {}", visitRequestId);
        medicalCertificateRepository.deleteByVisitRequestId(visitRequestId);
        
        // Update the hasMedicalCertificates field to false since no certificates remain
        medicalVisitRequestRepository.updateHasMedicalCertificates(visitRequestId, false);
    }
    
    @Override
    public void deleteCertificatesByEmployee(Long employeeId) {
        log.info("Deleting all certificates for employee: {}", employeeId);
        medicalCertificateRepository.deleteByEmployeeId(employeeId);
    }
    
    private void validateUploadData(MedicalCertificateUploadDTO uploadDTO) {
        if (uploadDTO.getVisitRequestId() == null) {
            throw new IllegalArgumentException("Visit request ID is required");
        }
        if (uploadDTO.getEmployeeId() == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (uploadDTO.getFileData() == null || uploadDTO.getFileData().length == 0) {
            throw new IllegalArgumentException("File data is required");
        }
        if (uploadDTO.getFileSize() == null || uploadDTO.getFileSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }
        if (uploadDTO.getContentType() == null || !ALLOWED_CONTENT_TYPES.contains(uploadDTO.getContentType())) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: PDF, JPEG, JPG, PNG, GIF");
        }
    }
    
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }
        if (file.getContentType() == null || !ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: PDF, JPEG, JPG, PNG, GIF");
        }
    }
    
    private String generateFileName(String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return "cert_" + UUID.randomUUID().toString() + extension;
    }
}
