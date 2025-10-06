package com.ohse.OSHapp.model.enums;

public enum MedicalVisitModality {
    PRESENTIEL("Présentiel"),
    DISTANCE("À distance");

    private final String displayName;

    MedicalVisitModality(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
