package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class RespiratorySystem {
    private String rhino;
    private String pharynx;
    private String lungs;
    private String pleura;
}
