package com.ohse.OSHapp.service.impl;

import com.ohse.OSHapp.model.User;
import com.ohse.OSHapp.repository.UserRepository;
import com.ohse.OSHapp.service.UserService;
import com.ohse.OSHapp.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.repository.EmployeeRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final KeycloakService keycloakService;
    private final EmployeeRepository employeeRepository;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public Map<String, Object> createUser(String email, String password, List<String> roles) {
        try {
            // First create user in Keycloak
            Map<String, Object> keycloakResult = keycloakService.createUserInKeycloak(email, password, roles);
            
            if (!(Boolean) keycloakResult.get("success")) {
                return keycloakResult; // Return Keycloak error
            }
            
            // Then create local user record (without password)
            User user = User.builder()
                .username(email.split("@")[0])
                .email(email)
                .active(true)
                .build();

            User savedUser = userRepository.save(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User created successfully in Keycloak and local database");
            result.put("user", savedUser);
            return result;
            
        } catch (Exception e) {
            log.error("Error creating user", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    @Transactional
    public Map<String, Object> updateUser(Long id, String email, List<String> roles, Boolean active, String password) {
        try {
            User user = getUserById(id);
            
            // Update in Keycloak
            Map<String, Object> keycloakResult = keycloakService.updateUserInKeycloak(
                user.getKeycloakId(), email, roles, active
            );
            
            if (!(Boolean) keycloakResult.get("success")) {
                return keycloakResult; // Return Keycloak error
            }
            
            // Update local user record
            if (email != null) {
                user.setEmail(email);
                user.setUsername(email.split("@")[0]);
            }
            if (active != null) {
                user.setActive(active);
            }
            
            User savedUser = userRepository.save(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User updated successfully in Keycloak and local database");
            result.put("user", savedUser);
            return result;
            
        } catch (Exception e) {
            log.error("Error updating user", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = getUserById(id);
        
        // Delete from Keycloak
        if (user.getKeycloakId() != null) {
            keycloakService.deleteUserFromKeycloak(user.getKeycloakId());
        }
        
        // Delete from local database
        userRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> syncKeycloakUsers() {
        return keycloakService.syncUsersFromKeycloak();
    }

    @Override
    public List<Map<String, Object>> getAllRoles() {
        return keycloakService.getKeycloakRoles();
    }

    @Override
    @Transactional
    public Map<String, Object> createRole(String roleName) {
        return keycloakService.createRoleInKeycloak(roleName);
    }

    @Override
    @Transactional
    public void deleteRole(String roleName) {
        keycloakService.deleteRoleFromKeycloak(roleName);
    }

    @Override
    public long getTotalUsers() {
        return userRepository.countAllUsers();
    }

    @Override
    public long getActiveUsers() {
        return userRepository.countActiveUsers();
    }

    @Override
    public User findByKeycloakId(String keycloakId) {
        return userRepository.findByKeycloakId(keycloakId)
            .orElse(null);
    }

    // Profile management methods
    
    @Override
    @Transactional
    public Map<String, Object> updateUserProfile(Long userId, Map<String, Object> profileData) {
        try {
            log.info("Updating user profile for user ID: {}", userId);
            log.info("Profile data: {}", profileData);
            User user = getUserById(userId);
            log.info("Found user: {} (current gender: {})", user.getEmail(), user.getGender());
            
            // Update profile fields
            if (profileData.containsKey("gender")) {
                String gender = (String) profileData.get("gender");
                log.info("Received gender value: '{}'", gender);
                String normalizedGender = normalizeGender(gender);
                log.info("Normalized gender: '{}'", normalizedGender);
                if (normalizedGender != null) {
                    user.setGender(normalizedGender);
                    log.info("Set gender for user {}: {} -> {}", user.getEmail(), gender, normalizedGender);
                } else {
                    log.warn("Invalid gender value received: {}", gender);
                }
            }
            if (profileData.containsKey("birthDate")) {
                String birthDateStr = (String) profileData.get("birthDate");
                if (birthDateStr != null && !birthDateStr.isEmpty()) {
                    try {
                        // Handle both ISO format and simple date format
                        if (birthDateStr.contains("T")) {
                            user.setBirthDate(java.time.LocalDateTime.parse(birthDateStr));
                        } else {
                            // Parse as LocalDate and convert to LocalDateTime
                            java.time.LocalDate date = java.time.LocalDate.parse(birthDateStr);
                            user.setBirthDate(date.atStartOfDay());
                        }
                    } catch (Exception e) {
                        log.warn("Could not parse birthDate: " + birthDateStr, e);
                    }
                }
            }
            if (profileData.containsKey("address")) {
                user.setAddress((String) profileData.get("address"));
            }
            if (profileData.containsKey("company")) {
                user.setCompany((String) profileData.get("company"));
            }
            if (profileData.containsKey("hireDate")) {
                String hireDateStr = (String) profileData.get("hireDate");
                if (hireDateStr != null && !hireDateStr.isEmpty()) {
                    try {
                        // Handle both ISO format and simple date format
                        if (hireDateStr.contains("T")) {
                            user.setHireDate(java.time.LocalDateTime.parse(hireDateStr));
                        } else {
                            // Parse as LocalDate and convert to LocalDateTime
                            java.time.LocalDate date = java.time.LocalDate.parse(hireDateStr);
                            user.setHireDate(date.atStartOfDay());
                        }
                    } catch (Exception e) {
                        log.warn("Could not parse hireDate: " + hireDateStr, e);
                    }
                }
            }
            if (profileData.containsKey("profession")) {
                user.setProfession((String) profileData.get("profession"));
            }
            if (profileData.containsKey("phoneNumber")) {
                user.setPhoneNumber((String) profileData.get("phoneNumber"));
            }
            if (profileData.containsKey("department")) {
                user.setDepartment((String) profileData.get("department"));
            }
            if (profileData.containsKey("matriculeNumber")) {
                String matriculeNumber = (String) profileData.get("matriculeNumber");
                log.info("Received matricule number update request: '{}' for user: {}", matriculeNumber, user.getEmail());
                if (matriculeNumber != null && !matriculeNumber.trim().isEmpty()) {
                    String trimmedMatricule = matriculeNumber.trim();
                    // Check if matricule number already exists for another user
                    Optional<User> existingUserWithMatricule = userRepository.findByMatriculeNumber(trimmedMatricule);
                    if (existingUserWithMatricule.isPresent() && !existingUserWithMatricule.get().getId().equals(userId)) {
                        log.warn("Matricule number '{}' already exists for user: {}", trimmedMatricule, existingUserWithMatricule.get().getEmail());
                        throw new IllegalArgumentException("Matricule number '" + trimmedMatricule + "' is already assigned to another user");
                    }
                    user.setMatriculeNumber(trimmedMatricule);
                    log.info("Successfully updated matricule number to '{}' for user: {}", trimmedMatricule, user.getEmail());
                } else {
                    log.info("Matricule number is null or empty, skipping update for user: {}", user.getEmail());
                }
            }
            
            // Generate dossier number if not exists
            if (user.getDossierNumber() == null || user.getDossierNumber().isEmpty()) {
                user.setDossierNumber(generateDossierNumber());
            }
            
            // Ensure keycloakRoles is not null to prevent JSON serialization issues
            if (user.getKeycloakRoles() == null) {
                user.setKeycloakRoles(new HashSet<>());
            }
            
            User savedUser = userRepository.save(user);
            log.info("User profile updated successfully: {}", savedUser);
            log.info("Saved user gender: '{}'", savedUser.getGender());
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User profile updated successfully");
            
            // Return clean user data without circular references
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", savedUser.getId());
            userData.put("username", savedUser.getUsername());
            userData.put("email", savedUser.getEmail());
            userData.put("keycloakId", savedUser.getKeycloakId());
            userData.put("gender", savedUser.getGender());
            userData.put("birthDate", savedUser.getBirthDate());
            userData.put("address", savedUser.getAddress());
            userData.put("company", savedUser.getCompany());
            userData.put("hireDate", savedUser.getHireDate());
            userData.put("profession", savedUser.getProfession());
            userData.put("phoneNumber", savedUser.getPhoneNumber());
            userData.put("department", savedUser.getDepartment());
            userData.put("dossierNumber", savedUser.getDossierNumber());
            userData.put("matriculeNumber", savedUser.getMatriculeNumber());
            userData.put("active", savedUser.isActive());
            userData.put("emailVerified", savedUser.isEmailVerified());
            userData.put("lastLogin", savedUser.getLastLogin());
            
            result.put("user", userData);
            return result;
            
        } catch (Exception e) {
            log.error("Error updating user profile", e);
            log.error("Profile data received: {}", profileData);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @Override
    public Map<String, Object> getUserProfile(Long userId) {
        try {
            User user = getUserById(userId);
            
            // Get employee profile data
            Optional<Employee> employeeOpt = employeeRepository.findByUserId(userId);
            
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("username", user.getUsername());
            profile.put("email", user.getEmail());
            
            if (employeeOpt.isPresent()) {
                Employee employee = employeeOpt.get();
                profile.put("dossierNumber", employee.getEmployeeId());
                profile.put("matriculeNumber", user.getMatriculeNumber());
                profile.put("gender", null); // Gender not stored in Employee entity
                profile.put("birthDate", employee.getBirthDate() != null ? employee.getBirthDate().toString() : null);
                profile.put("address", employee.getAddress());
                profile.put("company", "OHSE Capital"); // Default company name
                profile.put("hireDate", employee.getHireDate() != null ? employee.getHireDate().toString() : null);
                profile.put("profession", employee.getPosition());
                profile.put("phoneNumber", employee.getPhoneNumber());
                profile.put("department", employee.getDepartment());
                profile.put("firstName", employee.getFirstName());
                profile.put("lastName", employee.getLastName());
                profile.put("city", employee.getCity());
                profile.put("zipCode", employee.getZipCode());
                profile.put("country", employee.getCountry());
                profile.put("birthPlace", employee.getBirthPlace());
                profile.put("nationality", employee.getNationality());
                profile.put("profileCompleted", employee.isProfileCompleted());
                profile.put("medicalFitnessStatus", employee.getMedicalFitnessStatus());
            } else {
                // Return empty profile if no employee data exists
                profile.put("dossierNumber", null);
                profile.put("matriculeNumber", null);
                profile.put("gender", null);
                profile.put("birthDate", null);
                profile.put("address", null);
                profile.put("company", null);
                profile.put("hireDate", null);
                profile.put("profession", null);
                profile.put("phoneNumber", null);
                profile.put("department", null);
                profile.put("firstName", null);
                profile.put("lastName", null);
                profile.put("city", null);
                profile.put("zipCode", null);
                profile.put("country", null);
                profile.put("birthPlace", null);
                profile.put("nationality", null);
                profile.put("profileCompleted", false);
                profile.put("medicalFitnessStatus", null);
            }
            
            profile.put("active", user.isActive());
            
            log.info("Returning profile for user {}: {}", userId, profile);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("profile", profile);
            return result;
            
        } catch (Exception e) {
            log.error("Error getting user profile", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @Override
    public String generateDossierNumber() {
        // Generate a unique dossier number with format: OHSE-{timestamp}
        return "OHSE-" + System.currentTimeMillis();
    }

    private String normalizeGender(String gender) {
        if (gender == null) return null;
        String g = gender.trim();
        
        // Handle all possible input formats
        if (g.equalsIgnoreCase("male") || g.equals("MALE") || g.equals("Homme") || g.equals("homme")) {
            return "MALE";
        }
        if (g.equalsIgnoreCase("female") || g.equals("FEMALE") || g.equals("Femme") || g.equals("femme")) {
            return "FEMALE";
        }
        
        log.warn("Invalid gender value received: '{}'. Valid values are: MALE, FEMALE, Homme, Femme", gender);
        return null;
    }
    
    @Override
    @Transactional
    public Map<String, Object> createUserProfileFromKeycloak(String keycloakId, Map<String, Object> profileData) {
        try {
            // Check if user already exists
            Optional<User> existingUser = userRepository.findByKeycloakId(keycloakId);
            if (existingUser.isPresent()) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("error", "User profile already exists for Keycloak ID: " + keycloakId);
                return result;
            }
            
            // Create new user profile from Keycloak data
            String username = (String) profileData.get("username");
            String email = (String) profileData.get("email");
            
            // Use email as username if username is not provided
            if (username == null || username.isEmpty()) {
                username = email;
            }
            
            User user = User.builder()
                .keycloakId(keycloakId)
                .username(username)
                .email(email)
                .active(true)
                .keycloakRoles(new HashSet<>()) // Initialize empty set to prevent null pointer
                .build();
            
            // Set additional profile fields if available
            if (profileData.containsKey("gender")) {
                String gender = (String) profileData.get("gender");
                String normalizedGender = normalizeGender(gender);
                if (normalizedGender != null) {
                    user.setGender(normalizedGender);
                    log.info("Normalized gender for new user {}: {} -> {}", user.getEmail(), gender, normalizedGender);
                } else {
                    log.warn("Invalid gender value received for new user: {}", gender);
                }
            }
            if (profileData.containsKey("birthDate")) {
                String birthDateStr = (String) profileData.get("birthDate");
                if (birthDateStr != null && !birthDateStr.isEmpty()) {
                    try {
                        // Handle both ISO format and simple date format
                        if (birthDateStr.contains("T")) {
                            user.setBirthDate(java.time.LocalDateTime.parse(birthDateStr));
                        } else {
                            // Parse as LocalDate and convert to LocalDateTime
                            java.time.LocalDate date = java.time.LocalDate.parse(birthDateStr);
                            user.setBirthDate(date.atStartOfDay());
                        }
                    } catch (Exception e) {
                        log.warn("Could not parse birthDate: " + birthDateStr, e);
                    }
                }
            }
            if (profileData.containsKey("address")) {
                user.setAddress((String) profileData.get("address"));
            }
            if (profileData.containsKey("company")) {
                user.setCompany((String) profileData.get("company"));
            }
            if (profileData.containsKey("hireDate")) {
                String hireDateStr = (String) profileData.get("hireDate");
                if (hireDateStr != null && !hireDateStr.isEmpty()) {
                    user.setHireDate(java.time.LocalDateTime.parse(hireDateStr));
                }
            }
            if (profileData.containsKey("profession")) {
                user.setProfession((String) profileData.get("profession"));
            }
            if (profileData.containsKey("phoneNumber")) {
                user.setPhoneNumber((String) profileData.get("phoneNumber"));
            }
            if (profileData.containsKey("department")) {
                user.setDepartment((String) profileData.get("department"));
            }
            
            // Generate dossier number
            user.setDossierNumber(generateDossierNumber());
            
            User savedUser = userRepository.save(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User profile created successfully from Keycloak");
            
            // Return clean user data without circular references
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", savedUser.getId());
            userData.put("username", savedUser.getUsername());
            userData.put("email", savedUser.getEmail());
            userData.put("keycloakId", savedUser.getKeycloakId());
            userData.put("gender", savedUser.getGender());
            userData.put("birthDate", savedUser.getBirthDate());
            userData.put("address", savedUser.getAddress());
            userData.put("company", savedUser.getCompany());
            userData.put("hireDate", savedUser.getHireDate());
            userData.put("profession", savedUser.getProfession());
            userData.put("phoneNumber", savedUser.getPhoneNumber());
            userData.put("department", savedUser.getDepartment());
            userData.put("dossierNumber", savedUser.getDossierNumber());
            userData.put("active", savedUser.isActive());
            userData.put("emailVerified", savedUser.isEmailVerified());
            userData.put("lastLogin", savedUser.getLastLogin());
            
            result.put("user", userData);
            return result;
            
        } catch (Exception e) {
            log.error("Error creating user profile from Keycloak", e);
            log.error("Profile data received: {}", profileData);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

} 