package com.ohse.OSHapp.model.medicaldocument;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.util.Date;

@Embeddable
@Data
public class WorkHistory {
    private String companyName;
    private String jobTitle;
    private Date entryDate;
    private Date leavingDate;
}

