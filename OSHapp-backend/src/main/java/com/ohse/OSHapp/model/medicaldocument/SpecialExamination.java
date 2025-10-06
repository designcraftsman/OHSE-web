package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.util.Date;

@Embeddable
@Data
public class SpecialExamination {
    private String type;
    private Date date;
    private String result;
}
