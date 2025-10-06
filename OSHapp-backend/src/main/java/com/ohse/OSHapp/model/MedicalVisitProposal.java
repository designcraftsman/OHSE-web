package com.ohse.OSHapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_visit_proposals")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@ToString(exclude = "request")
@EqualsAndHashCode(exclude = "request")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalVisitProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private MedicalVisitRequest request;

    @Column(nullable = false)
    private LocalDate proposedDate;

    @Column(nullable = false, length = 10)
    private String proposedTime;

    @Column(nullable = false, length = 100)
    private String proposedBy;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalStatus status;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime proposedAt;

    public enum ProposalStatus {
        PENDING("En attente"),
        ACCEPTED("Accepté"),
        REJECTED("Rejeté");

        private final String displayName;

        ProposalStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
} 