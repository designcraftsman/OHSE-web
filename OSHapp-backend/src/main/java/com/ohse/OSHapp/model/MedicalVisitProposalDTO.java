package com.ohse.OSHapp.model;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalVisitProposalDTO {
    private Long id;
    private LocalDate proposedDate;
    private String proposedTime;
    private String proposedBy;
    private String reason;
    private MedicalVisitProposal.ProposalStatus status;
    private LocalDateTime proposedAt;
}
