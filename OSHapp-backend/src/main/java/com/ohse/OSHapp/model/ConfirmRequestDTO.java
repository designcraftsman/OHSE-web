package com.ohse.OSHapp.model;

import com.ohse.OSHapp.model.enums.MedicalVisitModality;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmRequestDTO {
    private LocalDate confirmedDate;
    private String confirmedTime;
    private String notes;
    private MedicalVisitModality modality;
}
