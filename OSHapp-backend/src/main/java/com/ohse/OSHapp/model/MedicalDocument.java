package com.ohse.OSHapp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ohse.OSHapp.model.medicaldocument.*;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.Set;

@Entity
@Data
public class MedicalDocument{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Link to Employee
    @ManyToOne
    @JsonIgnore
    private Employee employee;

    // Personal Info
    private String firstName;
    private String lastName;
    private String gender;
    private String birthLocation;
    private Date birthDate;
    private String jobTitle;
    private String registrationNumber;

    // Personal Background
    private String congenitalDisorders;
    private String diseases;
    private String surgicalInterventions;
    private String workAccidents;
    private String otherAccidents;
    private String nonCompensableOccupationalDiseases;
    private String compensableOccupationalDiseases;
    private String poisoningOtherThanOccupationalPoisonings;

    // Hereditary and Family History
    private String ascendantsHistory;
    private String spouseHistory;
    private String childrenHistory;
    private String collateralsHistory;

    // Medical Exams
    private Date medicalExaminationDate;
    private String doctor;
    private String teeth;
    private String integuments;
    private float height;
    private float weight;
    private String leftEarHearing;
    private String rightEarHearing;
    private String leftEyeFarVision;
    private String rightEyeFarVision;
    private String leftEyeNearVision;
    private String rightEyeNearVision;
    private String musculoskeletalSystem;
    @Embedded
    private RespiratorySystem respiratorySystem;
    @Embedded
    private CirculatorySystem circulatorySystem;
    private String spleen;
    private String lymphNodes;
    private String endocrinesGlands;
    private String neuropsyche;
    private String tremor;
    private String balance;
    private String tendons;
    private String eyepieces;
    private String contagiousDiseases;
    private String serologicalReactions;
    @ElementCollection
    private Set<SpecialExamination> specialExaminations;
    @ElementCollection
    private Set<Vaccination> vaccinations;

    // Radiological Examination
    private String radiologicalExamination;

    // Other
    private String workAbility;
    private String subjectPresenting;
    private String medicalConclusions;
    private String doctorObservations;

    // Added fields
    private String bloodType;
    private String bloodSign;
    @ElementCollection
    private Set<WorkHistory> workHistory;
    @Embedded
    private AbdomenDetails abdomenDetails;
    @Embedded
    private GenitourinarySystemDetails genitourinarySystemDetails;
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<AdditionalFile> additionalFiles;

    // New fields
    private String identityNumber;
    private String phone;
    private String familyHistoryNote;
    private Date entryDateToCompany;
    @Embedded
    @AttributeOverrides({
        // Biometry
        @AttributeOverride(name = "biometry.height", column = @Column(name = "workrecord_biometry_height")),
        @AttributeOverride(name = "biometry.chestCircumference", column = @Column(name = "workrecord_biometry_chest_circumference")),
        @AttributeOverride(name = "biometry.weight", column = @Column(name = "workrecord_biometry_weight")),
        // SensoryOrgans.Vision
        @AttributeOverride(name = "sensoryOrgans.vision.near", column = @Column(name = "workrecord_sensoryorgans_vision_near")),
        @AttributeOverride(name = "sensoryOrgans.vision.far", column = @Column(name = "workrecord_sensoryorgans_vision_far")),
        @AttributeOverride(name = "sensoryOrgans.vision.colors", column = @Column(name = "workrecord_sensoryorgans_vision_colors")),
        // SensoryOrgans direct fields
        @AttributeOverride(name = "sensoryOrgans.hearing", column = @Column(name = "workrecord_sensoryorgans_hearing")),
        @AttributeOverride(name = "sensoryOrgans.balance", column = @Column(name = "workrecord_sensoryorgans_balance")),
        @AttributeOverride(name = "sensoryOrgans.abilityToStand", column = @Column(name = "workrecord_sensoryorgans_ability_to_stand")),
        @AttributeOverride(name = "sensoryOrgans.movementsTrunk", column = @Column(name = "workrecord_sensoryorgans_movements_trunk")),
        @AttributeOverride(name = "sensoryOrgans.movementsPelvis", column = @Column(name = "workrecord_sensoryorgans_movements_pelvis")),
        @AttributeOverride(name = "sensoryOrgans.muscularStrengthTrunk", column = @Column(name = "workrecord_sensoryorgans_muscular_strength_trunk")),
        @AttributeOverride(name = "sensoryOrgans.muscularStrengthPelvis", column = @Column(name = "workrecord_sensoryorgans_muscular_strength_pelvis")),
        // ToleranceToAgents
        @AttributeOverride(name = "toleranceToAgents.mechanical", column = @Column(name = "workrecord_tolerancetoagents_mechanical")),
        @AttributeOverride(name = "toleranceToAgents.physicalTolerance", column = @Column(name = "workrecord_tolerancetoagents_physical_tolerance")),
        @AttributeOverride(name = "toleranceToAgents.physicalIntolerance", column = @Column(name = "workrecord_tolerancetoagents_physical_intolerance")),
        @AttributeOverride(name = "toleranceToAgents.chemicalSkinIrritants", column = @Column(name = "workrecord_tolerancetoagents_chemical_skin_irritants")),
        @AttributeOverride(name = "toleranceToAgents.chemicalRespiratoryIrritants", column = @Column(name = "workrecord_tolerancetoagents_chemical_respiratory_irritants")),
        @AttributeOverride(name = "toleranceToAgents.chemicalToxicAgents", column = @Column(name = "workrecord_tolerancetoagents_chemical_toxic_agents")),
        // WorkConditions
        @AttributeOverride(name = "workConditions.workingHours", column = @Column(name = "workrecord_workconditions_working_hours")),
        @AttributeOverride(name = "workConditions.travelRequirements", column = @Column(name = "workrecord_workconditions_travel_requirements")),
        @AttributeOverride(name = "workConditions.generalAssessment", column = @Column(name = "workrecord_workconditions_general_assessment")),
        @AttributeOverride(name = "workConditions.conclusion", column = @Column(name = "workrecord_workconditions_conclusion")),
        // Psychotechnical
        @AttributeOverride(name = "psychotechnical.fatigueOutsideWork", column = @Column(name = "workrecord_psychotechnical_fatigue_outside_work")),
        @AttributeOverride(name = "psychotechnical.educationLevel", column = @Column(name = "workrecord_psychotechnical_education_level")),
        @AttributeOverride(name = "psychotechnical.apprenticeship", column = @Column(name = "workrecord_psychotechnical_apprenticeship")),
        @AttributeOverride(name = "psychotechnical.certificateCAP", column = @Column(name = "workrecord_psychotechnical_certificate_cap")),
        @AttributeOverride(name = "psychotechnical.personalInterests", column = @Column(name = "workrecord_psychotechnical_personal_interests")),
        @AttributeOverride(name = "psychotechnical.monotonousWorkTolerance", column = @Column(name = "workrecord_psychotechnical_monotonous_work_tolerance")),
        @AttributeOverride(name = "psychotechnical.attentionWork", column = @Column(name = "workrecord_psychotechnical_attention_work")),
        @AttributeOverride(name = "psychotechnical.machineWork", column = @Column(name = "workrecord_psychotechnical_machine_work")),
        @AttributeOverride(name = "psychotechnical.responsibilityAcceptance", column = @Column(name = "workrecord_psychotechnical_responsibility_acceptance")),
        @AttributeOverride(name = "psychotechnical.technicalImprovementDesire", column = @Column(name = "workrecord_psychotechnical_technical_improvement_desire")),
        // PsychotechnicalExam
        @AttributeOverride(name = "psychotechnical.psychotechnicalExam.date", column = @Column(name = "workrecord_psychotechnical_exam_date")),
        @AttributeOverride(name = "psychotechnical.psychotechnicalExam.location", column = @Column(name = "workrecord_psychotechnical_exam_location")),
        @AttributeOverride(name = "psychotechnical.psychotechnicalExam.examNumber", column = @Column(name = "workrecord_psychotechnical_exam_number"))
    })
    private WorkRecord workRecord;
}
