package com.ohse.OSHapp.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter
@Setter
@ToString(exclude = {"user", "manager1", "manager2"})
@EqualsAndHashCode(exclude = {"user", "manager1", "manager2"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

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

    @ManyToOne
    @JoinColumn(name = "manager1_id")
    private Employee manager1;

    @ManyToOne
    @JoinColumn(name = "manager2_id")
    private Employee manager2;

    private boolean profileCompleted;

    // Additional fields
    private String gender; // Sexe (Homme/Femme)
    private String company; // Entreprise
    private String dossierNumber; // Numéro de dossier
    private String matriculeNumber; // Numéro de matricule

    // Medical fitness tracking
    private String medicalFitnessStatus; // APTE, INAPTE_TEMPORAIRE, INAPTE_PERMANENT
    private LocalDate nextMedicalVisit;
    private String lastMedicalVisitNotes;
} 