package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class CirculatorySystem {
    private String heartAndVessels;
    private String pulse;
    private String bloodPressure;
    private String varicoseVeins;
}
