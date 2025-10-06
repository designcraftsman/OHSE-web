package com.ohse.OSHapp.model;

import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProposeSlotDTO {
    private LocalDate proposedDate;
    private String proposedTime;
    private String reason;
    private String proposedBy;
    private com.ohse.OSHapp.model.enums.MedicalVisitModality modality; // PRESENTIEL or DISTANCE
}
