package com.ohse.OSHapp.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private boolean active;
    private String keycloakId;
    private LocalDateTime lastLogin;
    private List<String> roles;
    private String matriculeNumber; // Numéro de matricule (employee number)
    
    public static UserDTO fromUser(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .active(user.isActive())
                .keycloakId(user.getKeycloakId())
                .lastLogin(user.getLastLogin())
                .roles(new ArrayList<>(user.getKeycloakRoles()))
                .matriculeNumber(user.getMatriculeNumber())
                .build();
    }
} 