package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@Embeddable
public class WorkRecord {
    @Embeddable
    @Data
    public static class Biometry {
        private Float height;
        private Float chestCircumference;
        private Float weight;
        @ElementCollection(fetch = FetchType.EAGER)
        private List<Integer> biometricCode; // 1–14
    }

    @Embeddable
    @Data
    public static class SensoryOrgans {
        @Embeddable
        @Data
        public static class Vision {
            private String near;
            private String far;
            private String colors;
        }

        private Vision vision;
        private String hearing;
        private String balance;
        private String abilityToStand;
        private String movementsTrunk;
        private String movementsPelvis;
        private String muscularStrengthTrunk;
        private String muscularStrengthPelvis;
        @ElementCollection(fetch = FetchType.EAGER)
        private List<Integer> observationCode; // 1–5
    }

    @Embeddable
    @Data
    public static class ToleranceToAgents {
        private String mechanical; // vibrations
        private String physicalTolerance; // heat/cold tolerance
        private String physicalIntolerance; // heat/cold intolerance
        private String chemicalSkinIrritants;
        private String chemicalRespiratoryIrritants;
        private String chemicalToxicAgents;
    }

    @Embeddable
    @Data
    public static class WorkConditions {
        private String workingHours;
        private String travelRequirements;
        private String generalAssessment;
        private String conclusion;
    }

    @Embeddable
    @Data
    public static class Psychotechnical {
        private String fatigueOutsideWork;
        private String educationLevel;
        private String apprenticeship;
        private String certificateCAP;
        private String personalInterests;
        private String monotonousWorkTolerance;
        private String attentionWork;
        private String machineWork;
        private String responsibilityAcceptance;
        private String technicalImprovementDesire;
        private PsychotechnicalExam psychotechnicalExam;
    }

    @Embeddable
    @Data
    public static class PsychotechnicalExam {
        private Date date;
        private String location;
        private String examNumber;
    }

    @Embeddable
    @Data
    public static class JobHistory {
        private Date startDate;
        private Date endDate;
        private String position;
    }

    private Biometry biometry;
    private SensoryOrgans sensoryOrgans;
    private ToleranceToAgents toleranceToAgents;
    private WorkConditions workConditions;
    private Psychotechnical psychotechnical;
    @ElementCollection(fetch = FetchType.EAGER)
    private List<JobHistory> jobHistory;
}
