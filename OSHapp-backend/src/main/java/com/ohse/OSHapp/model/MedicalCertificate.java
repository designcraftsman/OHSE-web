package com.ohse.OSHapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Document(collection = "medical_certificates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalCertificate {
    
    @Id
    private String id;
    
    @Indexed
    private Long visitRequestId;
    
    @Indexed
    private Long employeeId;
    
    private String fileName;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private byte[] fileData;
    
    @Indexed
    private String uploadedBy;
    
    @Indexed
    private LocalDateTime uploadedAt;
    
    private String description;
    private String certificateType; // e.g., "CERTIFICAT_MEDICAL", "ORDONNANCE", "RAPPORT_MEDICAL"
    
    // Metadata for security and tracking
    private String uploaderEmail;
    private String uploaderRole;
    private String ipAddress;
    private String userAgent;
}
