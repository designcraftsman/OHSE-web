package com.ohse.OSHapp.model.medicaldocument;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdditionalFile {
    private String fileName;
    private String gridFsId; // MongoDB GridFS file id
    private String contentType;

    public AdditionalFile() {}
}
