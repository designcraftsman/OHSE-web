package com.ohse.OSHapp.model;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String position;
    private String department;
    private LocalDate hireDate;
    private String cin;
    private String cnss;
    private String phoneNumber;
    private String address;
    private String city;
    private String zipCode;
    private String country;
    private LocalDate birthDate;
    private String birthPlace;
    private String nationality;
    private String employeeId;
    private boolean profileCompleted;
    private String medicalFitnessStatus;
    private LocalDate nextMedicalVisit;
    private String lastMedicalVisitNotes;
    
    // Additional fields
    private String gender; // Sexe (Homme/Femme)
    private String company; // Entreprise
    private String dossierNumber; // Numéro de dossier
    private String matriculeNumber; // Numéro de matricule
    
    // User info
    private String email;
    private String username;
    private boolean active;
    private Long userId; // Add this field to get the user ID
    private String keycloakId; // Add this field to get the Keycloak ID
    
    // Manager info (just IDs to avoid circular reference)
    private Long manager1Id;
    private Long manager2Id;
    
    public static EmployeeDTO fromEmployee(Employee employee) {
        EmployeeDTO dto = EmployeeDTO.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .position(employee.getPosition())
                .department(employee.getDepartment())
                .hireDate(employee.getHireDate())
                .cin(employee.getCin())
                .cnss(employee.getCnss())
                .phoneNumber(employee.getPhoneNumber())
                .address(employee.getAddress())
                .city(employee.getCity())
                .zipCode(employee.getZipCode())
                .country(employee.getCountry())
                .birthDate(employee.getBirthDate())
                .birthPlace(employee.getBirthPlace())
                .nationality(employee.getNationality())
                .employeeId(employee.getEmployeeId())
                .profileCompleted(employee.isProfileCompleted())
                .medicalFitnessStatus(employee.getMedicalFitnessStatus())
                .nextMedicalVisit(employee.getNextMedicalVisit())
                .lastMedicalVisitNotes(employee.getLastMedicalVisitNotes())
                .gender(employee.getGender())
                .company(employee.getCompany())
                .dossierNumber(employee.getDossierNumber())
                .matriculeNumber(employee.getMatriculeNumber())
                .build();
        
        // Add user info if available
        if (employee.getUser() != null) {
            dto.setEmail(employee.getUser().getEmail());
            dto.setUsername(employee.getUser().getUsername());
            dto.setActive(employee.getUser().isActive());
            dto.setUserId(employee.getUser().getId()); // Populate userId
            dto.setKeycloakId(employee.getUser().getKeycloakId()); // Populate keycloakId
        }
        
        // Add manager IDs if available
        if (employee.getManager1() != null) {
            dto.setManager1Id(employee.getManager1().getId());
        }
        if (employee.getManager2() != null) {
            dto.setManager2Id(employee.getManager2().getId());
        }
        
        return dto;
    }
} 