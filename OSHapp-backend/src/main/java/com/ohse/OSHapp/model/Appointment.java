package com.ohse.OSHapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "appointments")
@Getter @Setter @ToString(exclude = {"comments"}) @EqualsAndHashCode(exclude = {"comments"})
@Builder @NoArgsConstructor @AllArgsConstructor
public class Appointment {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nurse_id")
    private Employee nurse;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Employee doctor;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentType type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;
    
    @Column(nullable = false)
    private String reason;
    
    @Column(nullable = false)
    private LocalDateTime scheduledTime;
    
    @Column
    private LocalDateTime requestedDate;
    
    @Column
    private LocalDateTime proposedDate;
    
    @Column
    private LocalDateTime actualStartTime;
    
    @Column
    private LocalDateTime actualEndTime;
    
    @Column
    private String location;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column
    private String urgency;
    
    @Column(columnDefinition = "TEXT")
    private String cancellationReason;
    
    @Column(columnDefinition = "TEXT")
    private String rescheduleReason;
    
    @ElementCollection
    @CollectionTable(name = "appointment_time_slots", joinColumns = @JoinColumn(name = "appointment_id"))
    @Column(name = "time_slot")
    private List<LocalDateTime> proposedTimeSlots = new ArrayList<>();
    
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AppointmentComment> comments = new ArrayList<>();
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    // Enums
    public enum AppointmentType {
        CONSULTATION("Consultation"),
        EXAMEN_MEDICAL("Examen médical"),
        SUIVI("Suivi"),
        URGENCE("Urgence"),
        PREVENTION("Prévention");
        
        private final String displayName;
        
        AppointmentType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum AppointmentStatus {
        REQUESTED("Demandé"),
        PROPOSED("Proposé"),
        CONFIRMED("Confirmé"),
        IN_PROGRESS("En cours"),
        COMPLETED("Terminé"),
        CANCELLED("Annulé"),
        NO_SHOW("Absence");
        
        private final String displayName;
        
        AppointmentStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum Priority {
        LOW("Faible"),
        MEDIUM("Moyenne"),
        HIGH("Élevée"),
        URGENT("Urgente");
        
        private final String displayName;
        
        Priority(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
} 