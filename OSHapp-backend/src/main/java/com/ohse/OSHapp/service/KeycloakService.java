package com.ohse.OSHapp.service;

import java.util.List;
import java.util.Map;

public interface KeycloakService {
    
    Map<String, Object> createUserInKeycloak(String email, String password, List<String> roles);
    
    Map<String, Object> updateUserInKeycloak(String keycloakId, String email, List<String> roles, Boolean enabled);
    
    void deleteUserFromKeycloak(String keycloakId);
    
    Map<String, Object> syncUsersFromKeycloak();
    
    List<Map<String, Object>> getKeycloakRoles();
    
    Map<String, Object> createRoleInKeycloak(String roleName);
    
    void deleteRoleFromKeycloak(String roleName);
    
    Map<String, Object> getUserFromKeycloak(String keycloakId);
    
    List<Map<String, Object>> getAllUsersFromKeycloak();
} 