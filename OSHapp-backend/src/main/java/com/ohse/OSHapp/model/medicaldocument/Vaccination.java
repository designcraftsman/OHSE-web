package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.util.Date;

@Embeddable
@Data
public class Vaccination {
    private String name;
    private Date date;
    private String serumInjections;
    private Date serumInjectionsDate;
}
