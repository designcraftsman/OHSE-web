package com.ohse.OSHapp.config;

import com.ohse.OSHapp.model.User;
import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.repository.UserRepository;
import com.ohse.OSHapp.repository.EmployeeRepository;
import com.ohse.OSHapp.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final KeycloakService keycloakService;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing application data...");
        
        // Uncomment the next line to clean up duplicate users/roles
        // cleanupDuplicateUsersAndRoles();

        // Create Keycloak roles if they don't exist
        createKeycloakRolesIfNotExist();

        // Create test users if they don't exist
        createTestUsersIfNotExist();

        // Force update all existing users with complete data
        forceUpdateAllUsersWithCompleteData();

        // Specifically check and fix users without gender
        fixUsersWithoutGender();

        // Force assign gender to any remaining users without gender
        forceAssignGenderToAllUsers();

        // Convert any users with "OTHER" gender to MALE or FEMALE
        convertOtherGenderToMaleOrFemale();

        // Set some test last login data
        setTestLastLoginData();

        log.info("Data initialization completed!");
    }

    private void cleanupDuplicateUsersAndRoles() {
        log.info("Cleaning up duplicate users and roles...");
        
        // Delete duplicate users
        String[] duplicateUsers = {
            "admin@oshapp.com", "rh@oshapp.com", "nurse@oshapp.com", 
            "doctor@oshapp.com", "employee@oshapp.com", "hse@oshapp.com"
        };
        
        for (String email : duplicateUsers) {
            try {
                // Find user in Keycloak and delete
                List<Map<String, Object>> users = keycloakService.getAllUsersFromKeycloak();
                for (Map<String, Object> user : users) {
                    if (email.equals(user.get("email"))) {
                        String userId = (String) user.get("id");
                        keycloakService.deleteUserFromKeycloak(userId);
                        log.info("Deleted duplicate user: {}", email);
                        break;
                    }
                }
            } catch (Exception e) {
                log.error("Error deleting user {}: {}", email, e.getMessage());
            }
        }
        
        // Delete duplicate roles
        String[] duplicateRoles = {"RH", "NURSE", "DOCTOR", "EMPLOYEE", "HSE"};
        
        for (String roleName : duplicateRoles) {
            try {
                keycloakService.deleteRoleFromKeycloak(roleName);
                log.info("Deleted duplicate role: {}", roleName);
            } catch (Exception e) {
                log.error("Error deleting role {}: {}", roleName, e.getMessage());
            }
        }
        
        log.info("Cleanup completed!");
    }

        private void createKeycloakRolesIfNotExist() {
        // Roles already exist in Keycloak, no need to create them
        log.info("Keycloak roles already configured in realm export");
    }

    private void createTestUsersIfNotExist() {
        // Create local user records for existing Keycloak users with actual Keycloak data
        try {
            List<Map<String, Object>> keycloakUsers = keycloakService.getAllUsersFromKeycloak();
            
            for (Map<String, Object> keycloakUser : keycloakUsers) {
                String email = (String) keycloakUser.get("email");
                String username = (String) keycloakUser.get("username");
                String firstName = (String) keycloakUser.get("firstName");
                String lastName = (String) keycloakUser.get("lastName");
                
                // Get roles from Keycloak
                List<String> roles = new ArrayList<>();
                if (keycloakUser.containsKey("roles")) {
                    @SuppressWarnings("unchecked")
                    List<String> keycloakRoles = (List<String>) keycloakUser.get("roles");
                    roles = keycloakRoles;
                }
                
                if (email != null && username != null && firstName != null && lastName != null) {
                    log.info("Creating local user for Keycloak user: {} {} ({})", firstName, lastName, email);
                    createLocalUserIfNotExists(email, username, firstName, lastName, roles);
                }
            }
        } catch (Exception e) {
            log.error("Error fetching Keycloak users: {}", e.getMessage());
        }
    }

    private void createLocalUserIfNotExists(String email, String username, String firstName, String lastName, List<String> roles) {
        try {
            // Check if user already exists
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent()) {
                log.info("Local user record already exists for: {}", email);
                return;
            }

            // Get Keycloak user ID
            String keycloakId = getKeycloakUserIdByEmail(email);
            if (keycloakId == null) {
                log.warn("Could not find Keycloak user for email: {}", email);
                return;
            }

            // Create new user
                User user = User.builder()
                    .username(username)
                    .email(email)
                .keycloakId(keycloakId)
                .emailVerified(true)
                    .active(true)
                .gender(getRandomGender()) // Add gender
                .dossierNumber("OHSE-" + System.currentTimeMillis())
                .matriculeNumber("MAT-" + System.currentTimeMillis()) // Add matricule number
                .company("OHSE CAPITAL")
                .hireDate(LocalDateTime.now().minusDays(30))
                .profession(getPositionFromRoles(roles))
                .phoneNumber(getMoroccanPhoneNumber())
                .department(getDepartmentFromRoles(roles))
                .address(getMoroccanAddress())
                .birthDate(LocalDateTime.now().minusYears(getRandomAge()))
                    .build();

            userRepository.save(user);
            log.info("Created new local user record for: {}", email);

                // Create employee profile
            Employee employee = Employee.builder()
                .user(user)
                .firstName(firstName)
                .lastName(lastName)
                .position(getPositionFromRoles(roles))
                .department(getDepartmentFromRoles(roles))
                .phoneNumber(getMoroccanPhoneNumber())
                .address(getMoroccanAddress())
                .city(getMoroccanCity())
                .zipCode(getMoroccanZipCode())
                .country("Maroc")
                .birthDate(LocalDate.now().minusYears(getRandomAge()))
                .birthPlace(getMoroccanBirthPlace())
                .nationality("Marocaine")
                .employeeId("OHSE-" + System.currentTimeMillis())
                .hireDate(LocalDate.now().minusDays(30))
                .medicalFitnessStatus("APTE")
                .profileCompleted(true)
                .build();

            employeeRepository.save(employee);
            log.info("Created employee profile for user: {}", email);

        } catch (Exception e) {
            log.error("Error creating local user: {}", email, e);
        }
    }

    private void updateExistingUserWithCompleteData(User user, String firstName, String lastName, List<String> roles) {
        try {
            // Update user fields if missing
            boolean userUpdated = false;
            
            if (user.getDossierNumber() == null || user.getDossierNumber().isEmpty()) {
                user.setDossierNumber("OHSE-" + System.currentTimeMillis());
                userUpdated = true;
            }
            if (user.getMatriculeNumber() == null || user.getMatriculeNumber().isEmpty()) {
                user.setMatriculeNumber("MAT-" + System.currentTimeMillis());
                userUpdated = true;
            }
            if (user.getCompany() == null || user.getCompany().isEmpty()) {
                user.setCompany("OHSE CAPITAL");
                userUpdated = true;
            }
            if (user.getHireDate() == null) {
                user.setHireDate(LocalDateTime.now().minusDays(30));
                userUpdated = true;
            }
            if (user.getProfession() == null || user.getProfession().isEmpty()) {
                user.setProfession(getPositionFromRoles(roles));
                userUpdated = true;
            }
            if (user.getPhoneNumber() == null || user.getPhoneNumber().isEmpty()) {
                user.setPhoneNumber(getMoroccanPhoneNumber());
                userUpdated = true;
            }
            if (user.getDepartment() == null || user.getDepartment().isEmpty()) {
                user.setDepartment(getDepartmentFromRoles(roles));
                userUpdated = true;
            }
            if (user.getAddress() == null || user.getAddress().isEmpty()) {
                user.setAddress(getMoroccanAddress());
                userUpdated = true;
            }
            if (user.getBirthDate() == null) {
                user.setBirthDate(LocalDateTime.now().minusYears(getRandomAge()));
                userUpdated = true;
            }
            // Always ensure gender is set
            if (user.getGender() == null || user.getGender().isEmpty()) {
                user.setGender(getRandomGender());
                userUpdated = true;
                log.info("Set gender for user {}: {}", user.getEmail(), user.getGender());
            }
            
            if (userUpdated) {
                userRepository.save(user);
                log.info("Updated user data for: {}", user.getEmail());
            }

            // Update existing employee profile with missing data
            var existingEmployee = employeeRepository.findByUserId(user.getId());
            
            if (existingEmployee.isEmpty()) {
                // Create employee profile if it doesn't exist
                Employee employee = Employee.builder()
                    .user(user)
                    .firstName(firstName)
                    .lastName(lastName)
                    .position(getPositionFromRoles(roles))
                    .department(getDepartmentFromRoles(roles))
                    .hireDate(LocalDate.now().minusDays(30))
                    .phoneNumber(getMoroccanPhoneNumber())
                    .address(getMoroccanAddress())
                    .city(getMoroccanCity())
                    .zipCode(getMoroccanZipCode())
                    .country("Maroc")
                    .birthDate(LocalDate.now().minusYears(getRandomAge()))
                    .birthPlace(getMoroccanBirthPlace())
                    .nationality("Marocaine")
                    .employeeId("OHSE-" + System.currentTimeMillis())
                    .profileCompleted(true)
                    .medicalFitnessStatus("APTE")
                    .build();

                employeeRepository.save(employee);
                log.info("Created missing employee profile for existing user: {}", user.getEmail());
            } else {
                // Update existing employee profile with missing data
                Employee employee = existingEmployee.get();
                boolean updated = false;
                
                // Always update names to ensure they match the new data
                if (!firstName.equals(employee.getFirstName()) || !lastName.equals(employee.getLastName())) {
                    employee.setFirstName(firstName);
                    employee.setLastName(lastName);
                    updated = true;
                    log.info("Updated employee names for {}: {} {} -> {} {}", 
                        user.getEmail(), employee.getFirstName(), employee.getLastName(), firstName, lastName);
                }
                if (employee.getPosition() == null || employee.getPosition().isEmpty()) {
                    employee.setPosition(getPositionFromRoles(roles));
                    updated = true;
                }
                if (employee.getDepartment() == null || employee.getDepartment().isEmpty()) {
                    employee.setDepartment(getDepartmentFromRoles(roles));
                    updated = true;
                }
                if (employee.getPhoneNumber() == null || employee.getPhoneNumber().isEmpty()) {
                    employee.setPhoneNumber(getMoroccanPhoneNumber());
                    updated = true;
                }
                if (employee.getAddress() == null || employee.getAddress().isEmpty()) {
                    employee.setAddress(getMoroccanAddress());
                    updated = true;
                }
                if (employee.getCity() == null || employee.getCity().isEmpty()) {
                    employee.setCity(getMoroccanCity());
                    updated = true;
                }
                if (employee.getZipCode() == null || employee.getZipCode().isEmpty()) {
                    employee.setZipCode(getMoroccanZipCode());
                    updated = true;
                }
                if (employee.getCountry() == null || employee.getCountry().isEmpty()) {
                    employee.setCountry("Maroc");
                    updated = true;
                }
                if (employee.getBirthDate() == null) {
                    employee.setBirthDate(LocalDate.now().minusYears(getRandomAge()));
                    updated = true;
                }
                if (employee.getBirthPlace() == null || employee.getBirthPlace().isEmpty()) {
                    employee.setBirthPlace(getMoroccanBirthPlace());
                    updated = true;
                }
                if (employee.getNationality() == null || employee.getNationality().isEmpty()) {
                    employee.setNationality("Marocaine");
                    updated = true;
                }
                if (employee.getEmployeeId() == null || employee.getEmployeeId().isEmpty()) {
                    employee.setEmployeeId("OHSE-" + System.currentTimeMillis());
                    updated = true;
                }
                if (employee.getHireDate() == null) {
                    employee.setHireDate(LocalDate.now().minusDays(30));
                    updated = true;
                }
                if (employee.getMedicalFitnessStatus() == null || employee.getMedicalFitnessStatus().isEmpty()) {
                    employee.setMedicalFitnessStatus("APTE");
                    updated = true;
                }
                
                // Always set profile as completed
                employee.setProfileCompleted(true);
                
                if (updated) {
                    employeeRepository.save(employee);
                    log.info("Updated existing employee profile for user: {} with complete data", user.getEmail());
                } else {
                    log.info("Employee profile already complete for user: {}", user.getEmail());
                }
            }
        } catch (Exception e) {
            log.error("Error updating existing user data: {}", user.getEmail(), e);
        }
    }

    private void forceUpdateAllUsersWithCompleteData() {
        log.info("Force updating all existing users with complete data...");
        
        List<User> users = userRepository.findAll();
        for (User user : users) {
            try {
                // Get actual user data from Keycloak
                List<Map<String, Object>> keycloakUsers = keycloakService.getAllUsersFromKeycloak();
                Map<String, Object> keycloakUser = null;
                
                for (Map<String, Object> ku : keycloakUsers) {
                    if (user.getEmail().equals(ku.get("email"))) {
                        keycloakUser = ku;
                        break;
                    }
                }
                
                if (keycloakUser != null) {
                    String firstName = (String) keycloakUser.get("firstName");
                    String lastName = (String) keycloakUser.get("lastName");
                    String username = (String) keycloakUser.get("username");
                    
                    // Get roles from Keycloak
                    List<String> roles = new ArrayList<>();
                    if (keycloakUser.containsKey("roles")) {
                        @SuppressWarnings("unchecked")
                        List<String> keycloakRoles = (List<String>) keycloakUser.get("roles");
                        roles = keycloakRoles;
                    }
                    
                    log.info("Updating user {} with Keycloak data: {} {} (roles: {})", 
                        user.getEmail(), firstName, lastName, roles);
                    
                    updateExistingUserWithCompleteData(user, firstName, lastName, roles);
                } else {
                    log.warn("Could not find Keycloak user for email: {}", user.getEmail());
                }
            } catch (Exception e) {
                log.error("Error updating user {}: {}", user.getEmail(), e.getMessage());
            }
        }
        log.info("Force update completed!");
    }
    
    private String getPositionFromRoles(List<String> roles) {
        if (roles.contains("ADMIN")) return "Administrateur";
        if (roles.contains("RESP_RH")) return "Responsable RH";
        if (roles.contains("INFIRMIER_ST")) return "Infirmier SST";
        if (roles.contains("MEDECIN_TRAVAIL")) return "Médecin du Travail";
        if (roles.contains("RESP_HSE")) return "Responsable HSE";
        if (roles.contains("SALARIE")) return "Employé";
        return "Employé";
    }

    private String getDepartmentFromRoles(List<String> roles) {
        if (roles.contains("ADMIN")) return "Administration";
        if (roles.contains("RESP_RH")) return "Ressources Humaines";
        if (roles.contains("INFIRMIER_ST")) return "Service Médical";
        if (roles.contains("MEDECIN_TRAVAIL")) return "Service Médical";
        if (roles.contains("RESP_HSE")) return "HSE";
        if (roles.contains("SALARIE")) return "Opérations";
        return "Opérations";
    }
    
    // Moroccan data helper methods
    private String getMoroccanPhoneNumber() {
        String[] prefixes = {"+212 6", "+212 7"};
        String prefix = prefixes[(int) (Math.random() * prefixes.length)];
        String number = String.format("%08d", (int) (Math.random() * 100000000));
        return prefix + " " + number.substring(0, 2) + " " + number.substring(2, 4) + " " + number.substring(4, 6) + " " + number.substring(6, 8);
    }
    
    private String getMoroccanAddress() {
        String[] addresses = {
            "32 Rue Hassan II, Quartier Gueliz",
            "45 Avenue Mohammed V, Centre Ville",
            "78 Boulevard Mohammed VI, Agdal",
            "123 Rue de la Liberté, Hay Riad",
            "56 Avenue des Nations Unies, Hassan",
            "89 Rue Ibn Sina, Agdal",
            "234 Boulevard Zerktouni, Maarif",
            "67 Rue Oum Errabia, Palmiers"
        };
        return addresses[(int) (Math.random() * addresses.length)];
    }
    
    private String getMoroccanCity() {
        String[] cities = {"Casablanca", "Rabat", "Marrakech", "Fès", "Agadir", "Tanger", "Meknès", "Oujda"};
        return cities[(int) (Math.random() * cities.length)];
    }
    
    private String getMoroccanZipCode() {
        String[] zipCodes = {"20000", "10000", "40000", "30000", "80000", "90000", "50000", "60000"};
        return zipCodes[(int) (Math.random() * zipCodes.length)];
    }
    
    private String getMoroccanBirthPlace() {
        String[] birthPlaces = {"Casablanca", "Rabat", "Marrakech", "Fès", "Agadir", "Tanger", "Meknès", "Oujda", "Kénitra", "Safi"};
        return birthPlaces[(int) (Math.random() * birthPlaces.length)];
    }
    
    private int getRandomAge() {
        return 25 + (int) (Math.random() * 25); // Age between 25-50
    }

    private String getRandomGender() {
        String[] genders = {"MALE", "FEMALE"};
        return genders[(int) (Math.random() * genders.length)];
    }
    
    private String getKeycloakUserIdByEmail(String email) {
        try {
            List<Map<String, Object>> users = keycloakService.getAllUsersFromKeycloak();
            for (Map<String, Object> user : users) {
                if (email.equals(user.get("email"))) {
                    return (String) user.get("id");
                }
            }
            log.warn("Keycloak user not found for email: {}", email);
            return null;
        } catch (Exception e) {
            log.error("Error fetching Keycloak user ID for email {}: {}", email, e.getMessage());
            return null;
        }
    }
    
    private void setTestLastLoginData() {
        log.info("Setting test last login data for OHSE Capital users...");
        
        // Set different last login times for different users
        String[] testEmails = {
            "admin@example.com",
            "rh@example.com", 
            "infirmier@example.com",
            "medecin@example.com",
            "hse@example.com",
            "salarie@example.com",
            "battlehuma1@gmail.com"
        };
        
        for (String email : testEmails) {
            try {
                var existingUser = userRepository.findByEmail(email);
                if (existingUser.isPresent()) {
                    User user = existingUser.get();
                    // Set last login to a random time within the last 7 days
                    int randomDays = (int) (Math.random() * 7);
                    int randomHours = (int) (Math.random() * 24);
                    user.setLastLogin(java.time.LocalDateTime.now().minusDays(randomDays).minusHours(randomHours));
                    userRepository.save(user);
                    log.info("Set last login for {}: {}", email, user.getLastLogin());
                }
            } catch (Exception e) {
                log.error("Error setting last login for {}: {}", email, e.getMessage());
            }
        }
    }

    private void fixUsersWithoutGender() {
        log.info("Checking and fixing users without gender...");
        
        // Get all users and normalize their gender
        List<User> allUsers = userRepository.findAll();
        int fixedCount = 0;
        int normalizedCount = 0;
        
        for (User user : allUsers) {
            String originalGender = user.getGender();
            String normalizedGender = normalizeGender(originalGender);
            
            if (normalizedGender == null) {
                // User has invalid or missing gender, assign random
                String randomGender = getRandomGender();
                log.warn("User {} has invalid gender '{}'. Setting to {}.", user.getEmail(), originalGender, randomGender);
                user.setGender(randomGender);
                userRepository.save(user);
                fixedCount++;
            } else if (!normalizedGender.equals(originalGender)) {
                // User has gender that needs normalization
                log.info("User {} gender '{}' normalized to '{}'.", user.getEmail(), originalGender, normalizedGender);
                user.setGender(normalizedGender);
                userRepository.save(user);
                normalizedCount++;
            }
        }
        
        log.info("Gender fix completed. Fixed {} users with invalid gender, normalized {} users, out of {} total users.", 
                fixedCount, normalizedCount, allUsers.size());
    }

    private void forceAssignGenderToAllUsers() {
        log.info("Force assigning gender to all users without gender...");
        List<User> users = userRepository.findAll();
        int assignedCount = 0;
        for (User user : users) {
            if (user.getGender() == null || user.getGender().isEmpty()) {
                String randomGender = getRandomGender();
                user.setGender(randomGender);
                userRepository.save(user);
                assignedCount++;
                log.info("Assigned gender '{}' to user: {}", randomGender, user.getEmail());
            }
        }
        log.info("Force assignment completed. Assigned gender to {} users.", assignedCount);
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

    private void convertOtherGenderToMaleOrFemale() {
        log.info("Converting users with 'OTHER' gender to MALE or FEMALE...");
        List<User> users = userRepository.findAll();
        int convertedCount = 0;
        for (User user : users) {
            if (user.getGender() != null && user.getGender().equalsIgnoreCase("OTHER")) {
                String randomGender = getRandomGender();
                user.setGender(randomGender);
                userRepository.save(user);
                convertedCount++;
                log.info("Converted user {} gender from 'OTHER' to '{}'.", user.getEmail(), randomGender);
            }
        }
        log.info("Conversion completed. Converted {} users with 'OTHER' gender.", convertedCount);
    }
}
