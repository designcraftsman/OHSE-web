package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.MedicalCertificate;
import com.ohse.OSHapp.model.MedicalCertificateUploadDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MedicalCertificateService {
    
    MedicalCertificate uploadCertificate(MedicalCertificateUploadDTO uploadDTO, String uploadedBy, String uploaderEmail, String uploaderRole);
    
    MedicalCertificate uploadCertificateFile(Long visitRequestId, Long employeeId, MultipartFile file, String description, String certificateType, String uploadedBy, String uploaderEmail, String uploaderRole);
    
    List<MedicalCertificate> getCertificatesByVisitRequest(Long visitRequestId);
    
    List<MedicalCertificate> getCertificatesByEmployee(Long employeeId);
    
    MedicalCertificate getCertificateById(String certificateId);
    
    byte[] getCertificateFile(String certificateId);
    
    void deleteCertificate(String certificateId);
    
    void deleteCertificatesByVisitRequest(Long visitRequestId);
    
    void deleteCertificatesByEmployee(Long employeeId);
}
