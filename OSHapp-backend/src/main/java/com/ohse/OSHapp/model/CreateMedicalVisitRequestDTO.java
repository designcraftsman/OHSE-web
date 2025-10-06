package com.ohse.OSHapp.model;

import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMedicalVisitRequestDTO {
    private String motif;
    private LocalDate dateSouhaitee;
    private String heureSouhaitee;
    private String notes;
    // New fields for typed visits
    private com.ohse.OSHapp.model.enums.MedicalVisitType visitType; // default SPONTANEE if null
    private LocalDate dueDate; // RH may set deadline (e.g., 15 days)
    private String repriseCategory; // for REPRISE only
    private String repriseDetails;  // extra info, optional
}
