package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class GenitourinarySystemDetails {
    private String urinary;
    private String genital;
    private String albumin;
    private String sugar;
    private String period;
}

