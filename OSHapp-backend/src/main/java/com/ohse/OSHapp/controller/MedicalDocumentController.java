package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.model.CreateMedicalDocumentRequestDTO;
import com.ohse.OSHapp.model.MedicalDocument;
import com.ohse.OSHapp.model.MedicalDocumentResponseDTO;
import com.ohse.OSHapp.model.medicaldocument.AdditionalFile;
import com.ohse.OSHapp.service.GridFsFileService;
import com.ohse.OSHapp.service.MedicalDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/medical-document")
public class MedicalDocumentController {
    private final MedicalDocumentService medicalDocumentService;
    private final GridFsFileService gridFsFileService;

    @Value("${medicaldocument.upload-dir:uploads/medical-documents}")
    private String uploadDir;

    @Autowired
    public MedicalDocumentController(MedicalDocumentService medicalDocumentService, GridFsFileService gridFsFileService) {
        this.medicalDocumentService = medicalDocumentService;
        this.gridFsFileService = gridFsFileService;
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<MedicalDocumentResponseDTO> getMedicalDocumentByEmployeeId(@PathVariable Long employeeId) {
        Optional<MedicalDocumentResponseDTO> medicalDocument = medicalDocumentService.getMedicalDocumentDtoByEmployeeId(employeeId);
        return medicalDocument.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/employee/{employeeId}")
    public ResponseEntity<MedicalDocumentResponseDTO> createMedicalDocumentForEmployee(
            @PathVariable Long employeeId,
            @RequestBody CreateMedicalDocumentRequestDTO dto) {
        MedicalDocument created = medicalDocumentService.createMedicalDocumentForEmployee(employeeId, dto);
        if (created == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(201).body(MedicalDocumentResponseDTO.fromEntity(created));
    }

    @PutMapping("/{documentId}")
    @PreAuthorize("hasRole('MEDECIN_TRAVAIL')")
    public ResponseEntity<MedicalDocumentResponseDTO> updateMedicalDocument(
            @PathVariable Integer documentId,
            @RequestBody CreateMedicalDocumentRequestDTO dto) {
        return medicalDocumentService.updateMedicalDocument(documentId, dto)
                .map(doc -> ResponseEntity.ok(MedicalDocumentResponseDTO.fromEntity(doc)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    @PreAuthorize("hasRole('MEDECIN_TRAVAIL')")
    public ResponseEntity<List<MedicalDocumentResponseDTO>> getAllMedicalDocuments() {
        List<MedicalDocument> documents = medicalDocumentService.getAllMedicalDocuments();
        List<MedicalDocumentResponseDTO> dtos = documents.stream()
                .map(MedicalDocumentResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{documentId}")
    @PreAuthorize("hasRole('MEDECIN_TRAVAIL')")
    public ResponseEntity<MedicalDocumentResponseDTO> getMedicalDocumentById(@PathVariable Integer documentId) {
        Optional<MedicalDocumentResponseDTO> document = medicalDocumentService.getMedicalDocumentDtoById(documentId);
        return document.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('MEDECIN_TRAVAIL')")
    public ResponseEntity<List<MedicalDocumentResponseDTO>> searchMedicalDocuments(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String registrationNumber,
            @RequestParam(required = false) String jobTitle,
            @RequestParam(required = false) String gender
    ) {
        List<MedicalDocumentResponseDTO> results = medicalDocumentService.searchMedicalDocuments(
                firstName, lastName, registrationNumber, jobTitle, gender);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/{documentId}/file")
    @PreAuthorize("hasRole('MEDECIN_TRAVAIL')")
    public ResponseEntity<?> uploadAdditionalFile(@PathVariable Integer documentId, @RequestParam("file") MultipartFile file) {
        try {
            String gridFsId = gridFsFileService.storeFile(file);
            AdditionalFile additionalFile = new AdditionalFile();
            additionalFile.setFileName(file.getOriginalFilename());
            additionalFile.setGridFsId(gridFsId);
            additionalFile.setContentType(file.getContentType());
            boolean success = medicalDocumentService.addAdditionalFile(documentId, additionalFile);
            if (!success) return ResponseEntity.notFound().build();
            return ResponseEntity.ok().body("File uploaded successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed");
        }
    }

    @PostMapping("/{documentId}/files")
    @PreAuthorize("hasRole('MEDECIN_TRAVAIL')")
    public ResponseEntity<?> uploadAdditionalFiles(@PathVariable Integer documentId, @RequestParam("files") MultipartFile[] files) {
        try {
            List<AdditionalFile> uploadedFiles = new ArrayList<>();
            for (MultipartFile file : files) {
                String gridFsId = gridFsFileService.storeFile(file);
                AdditionalFile additionalFile = new AdditionalFile();
                additionalFile.setFileName(file.getOriginalFilename());
                additionalFile.setGridFsId(gridFsId);
                additionalFile.setContentType(file.getContentType());
                uploadedFiles.add(additionalFile);
            }
            boolean success = medicalDocumentService.addAdditionalFiles(documentId, uploadedFiles);
            if (!success) return ResponseEntity.notFound().build();
            return ResponseEntity.ok().body("Files uploaded successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed");
        }
    }

    @GetMapping("/file/{documentId}/{fileName}")
    public ResponseEntity<Resource> serveMedicalDocumentFile(@PathVariable Integer documentId, @PathVariable String fileName) {
        Optional<MedicalDocumentResponseDTO> documentOpt = medicalDocumentService.getMedicalDocumentDtoById(documentId);
        if (documentOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        MedicalDocumentResponseDTO document = documentOpt.get();
        AdditionalFile fileMeta = document.getAdditionalFiles() != null ? document.getAdditionalFiles().stream()
                .filter(f -> f.getFileName().equals(fileName)).findFirst().orElse(null) : null;
        if (fileMeta == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            var resource = gridFsFileService.getFileById(fileMeta.getGridFsId());
            if (resource == null || !resource.exists()) {
                return ResponseEntity.notFound().build();
            }
            String contentType = fileMeta.getContentType() != null ? fileMeta.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteMedicalDocument(@PathVariable Integer documentId) {
        boolean deleted = medicalDocumentService.deleteMedicalDocument(documentId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{documentId}/additional-files")
    public ResponseEntity<MedicalDocumentResponseDTO> deleteAdditionalFiles(
            @PathVariable Integer documentId,
            @RequestBody List<AdditionalFile> filesToDelete) {
        MedicalDocumentResponseDTO updated = medicalDocumentService.deleteAdditionalFiles(documentId, filesToDelete);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }
}
