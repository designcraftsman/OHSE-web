package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.User;

import java.util.List;
import java.util.Map;

public interface UserService {
    
    List<User> getAllUsers();
    
    User getUserById(Long id);
    
    User getUserByEmail(String email);
    
    Map<String, Object> createUser(String email, String password, List<String> roles);
    
    Map<String, Object> updateUser(Long id, String email, List<String> roles, Boolean active, String password);
    
    void deleteUser(Long id);
    
    Map<String, Object> syncKeycloakUsers();
    
    List<Map<String, Object>> getAllRoles();
    
    Map<String, Object> createRole(String roleName);
    
    void deleteRole(String roleName);
    
    long getTotalUsers();
    
    long getActiveUsers();
    
    // Profile management methods
    Map<String, Object> updateUserProfile(Long userId, Map<String, Object> profileData);
    
    Map<String, Object> getUserProfile(Long userId);
    
    String generateDossierNumber();
    
    // Keycloak integration methods
    User findByKeycloakId(String keycloakId);
    
    Map<String, Object> createUserProfileFromKeycloak(String keycloakId, Map<String, Object> profileData);
    

} 