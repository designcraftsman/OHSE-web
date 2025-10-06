package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class AbdomenDetails {
    private String stomach;
    private String intestines;
    private String liver;
    private String walls;
    private String hernias;
    private String ptosis;
}

