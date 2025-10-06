package com.ohse.OSHapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalCertificateUploadDTO {
    
    private Long visitRequestId;
    private Long employeeId;
    private String description;
    private String certificateType;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private byte[] fileData;
}
