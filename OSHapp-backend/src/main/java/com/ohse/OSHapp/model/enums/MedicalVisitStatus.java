package com.ohse.OSHapp.model.enums;

public enum MedicalVisitStatus {
    PENDING("En attente"),
    PROPOSED("Créneau alternatif proposé"),
    CONFIRMED("Confirmé"),
    CANCELLED("Annulé"),
    REJECTED("Rejeté");

    private final String displayName;

    MedicalVisitStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
} 