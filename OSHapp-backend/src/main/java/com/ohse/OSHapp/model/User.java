package com.ohse.OSHapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "username"),
    @UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@ToString(exclude = {"employee"})
@EqualsAndHashCode(exclude = {"employee"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    // Keycloak integration fields
    private String keycloakId;
    private LocalDateTime lastLogin;
    private boolean emailVerified;
    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now(); // Track creation time

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Employee employee;

    // General Information Fields
    @Column(name = "dossier_number", unique = true)
    private String dossierNumber; // Numéro de dossier (auto-generated)
    
    @Column(name = "matricule_number", unique = true)
    private String matriculeNumber; // Numéro de matricule (employee number)
    
    @Column(name = "gender")
    private String gender; // Sexe (Homme/Femme/Autre)
    
    @Column(name = "birth_date")
    private LocalDateTime birthDate; // Date de naissance
    
    @Column(name = "address", columnDefinition = "TEXT")
    private String address; // Adresse du domicile
    
    @Column(name = "company")
    private String company; // Nom de l'entreprise
    
    @Column(name = "hire_date")
    private LocalDateTime hireDate; // Date d'embauche
    
    @Column(name = "profession")
    private String profession; // Poste occupé

    // Additional fields
    @Column(name = "phone_number")
    private String phoneNumber; // Numéro de téléphone
    
    @Column(name = "department")
    private String department; // Département

    // We'll get roles from Keycloak JWT token, not store them locally
    @Transient
    private Set<String> keycloakRoles = new HashSet<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return keycloakRoles.stream()
            .map(SimpleGrantedAuthority::new)
            .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        // No password stored locally - handled by Keycloak
        return null;
    }

    @Override
    public boolean isAccountNonExpired() {
        return active;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return active;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    public boolean hasRole(String roleName) {
        return keycloakRoles.contains(roleName);
    }

    public boolean hasAnyRole(String... roleNames) {
        for (String roleName : roleNames) {
            if (keycloakRoles.contains(roleName)) {
                return true;
            }
        }
        return false;
    }

    public void setKeycloakRoles(Set<String> roles) {
        this.keycloakRoles = roles;
    }
} 