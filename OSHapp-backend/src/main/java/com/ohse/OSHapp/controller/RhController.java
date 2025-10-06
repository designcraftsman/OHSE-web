package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.model.EmployeeDTO;
import com.ohse.OSHapp.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import com.ohse.OSHapp.model.User;
import com.ohse.OSHapp.service.UserService;
import org.springframework.http.HttpStatus;
import com.ohse.OSHapp.repository.UserRepository;
import java.util.Optional;
import com.ohse.OSHapp.repository.EmployeeRepository;

@RestController
@RequestMapping("/api/v1/rh")
@PreAuthorize("hasRole('RESP_RH')")
@RequiredArgsConstructor
@Slf4j
public class RhController {

    private final EmployeeService employeeService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @GetMapping("/hello")
    public String helloRh() {
        return "Hello RESPONSABLE RH";
    }

    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        try {
            List<Employee> employees = employeeService.getAllEmployeesWithUserData();
            List<EmployeeDTO> employeeDTOs = employees.stream()
                    .map(EmployeeDTO::fromEmployee)
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(employeeDTOs);
        } catch (Exception e) {
            log.error("Error fetching employees", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(EmployeeDTO.fromEmployee(employee));
        } catch (Exception e) {
            log.error("Error getting employee by ID: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/employees")
    public ResponseEntity<Map<String, Object>> createEmployee(@RequestBody Map<String, Object> employeeData) {
        try {
            // This is a placeholder - you'll need to implement the actual employee creation logic
            log.info("Employee creation requested: {}", employeeData);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Employee creation endpoint created - implementation needed");
            response.put("id", UUID.randomUUID().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating employee", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<Map<String, Object>> updateEmployee(@PathVariable Long id, @RequestBody Map<String, Object> employeeData) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Update employee fields
            if (employeeData.containsKey("firstName")) {
                employee.setFirstName((String) employeeData.get("firstName"));
            }
            if (employeeData.containsKey("lastName")) {
                employee.setLastName((String) employeeData.get("lastName"));
            }
            if (employeeData.containsKey("position")) {
                employee.setPosition((String) employeeData.get("position"));
            }
            if (employeeData.containsKey("department")) {
                employee.setDepartment((String) employeeData.get("department"));
            }
            if (employeeData.containsKey("phoneNumber")) {
                employee.setPhoneNumber((String) employeeData.get("phoneNumber"));
            }
            if (employeeData.containsKey("address")) {
                employee.setAddress((String) employeeData.get("address"));
            }
            if (employeeData.containsKey("city")) {
                employee.setCity((String) employeeData.get("city"));
            }
            if (employeeData.containsKey("zipCode")) {
                employee.setZipCode((String) employeeData.get("zipCode"));
            }
            if (employeeData.containsKey("country")) {
                employee.setCountry((String) employeeData.get("country"));
            }
            if (employeeData.containsKey("birthDate")) {
                String birthDateStr = (String) employeeData.get("birthDate");
                if (birthDateStr != null && !birthDateStr.isEmpty()) {
                    employee.setBirthDate(LocalDate.parse(birthDateStr));
                }
            }
            if (employeeData.containsKey("birthPlace")) {
                employee.setBirthPlace((String) employeeData.get("birthPlace"));
            }
            if (employeeData.containsKey("nationality")) {
                employee.setNationality((String) employeeData.get("nationality"));
            }
            if (employeeData.containsKey("cin")) {
                employee.setCin((String) employeeData.get("cin"));
            }
            if (employeeData.containsKey("cnss")) {
                employee.setCnss((String) employeeData.get("cnss"));
            }
            if (employeeData.containsKey("hireDate")) {
                String hireDateStr = (String) employeeData.get("hireDate");
                if (hireDateStr != null && !hireDateStr.isEmpty()) {
                    employee.setHireDate(LocalDate.parse(hireDateStr));
                }
            }
            if (employeeData.containsKey("company")) {
                employee.setCompany((String) employeeData.get("company"));
            }
            if (employeeData.containsKey("dossierNumber")) {
                employee.setDossierNumber((String) employeeData.get("dossierNumber"));
            }
            if (employeeData.containsKey("matriculeNumber")) {
                employee.setMatriculeNumber((String) employeeData.get("matriculeNumber"));
            }
            if (employeeData.containsKey("gender")) {
                employee.setGender((String) employeeData.get("gender"));
            }
            
            // Save the updated employee
            employeeService.updateEmployee(employee);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Employee updated successfully");
            response.put("id", id);
            
            log.info("Updated employee with ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error updating employee: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Map<String, Object>> deleteEmployee(@PathVariable Long id) {
        try {
            // This is a placeholder - you'll need to implement the actual employee deletion logic
            log.info("Employee deletion requested for ID: {}", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Employee deletion endpoint created - implementation needed");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error deleting employee: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/employees/bulk-import")
    public ResponseEntity<Map<String, Object>> bulkImportEmployees(@RequestBody List<Map<String, Object>> rows) {
        try {
            List<Map<String, Object>> results = new java.util.ArrayList<>();
            int successCount = 0;
            int errorCount = 0;

            for (Map<String, Object> row : rows) {
                try {
                    // Required fields
                    String email = (String) row.get("email");
                    String firstName = (String) row.get("firstName");
                    String lastName = (String) row.get("lastName");
                    if (email == null || email.isBlank() || firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
                        throw new IllegalArgumentException("Missing required fields: firstName, lastName, email");
                    }

                    // Create or find existing user
                    List<String> roles = java.util.List.of("SALARIE");
                    User savedUser;
                    
                    // First check if user already exists in local database
                    Optional<User> existingUser = userRepository.findByEmail(email);
                    if (existingUser.isPresent()) {
                        // User exists locally, use it
                        savedUser = existingUser.get();
                        log.info("Using existing user for email: {}", email);
                    } else {
                        // Try to create new user
                        Map<String, Object> userCreate = userService.createUser(email, "Welcome123!", roles);
                        if (!(Boolean) userCreate.getOrDefault("success", false)) {
                            // If creation fails due to existing user in Keycloak, try to find and sync
                            String errorMsg = userCreate.getOrDefault("error", "").toString();
                            if (errorMsg.contains("User exists with same email")) {
                                log.info("User exists in Keycloak but not locally, syncing: {}", email);
                                // Try to sync from Keycloak
                                Map<String, Object> syncResult = userService.syncKeycloakUsers();
                                if ((Boolean) syncResult.getOrDefault("success", false)) {
                                    // Try to find the user again after sync
                                    existingUser = userRepository.findByEmail(email);
                                    if (existingUser.isPresent()) {
                                        savedUser = existingUser.get();
                                        log.info("Successfully synced user from Keycloak: {}", email);
                                    } else {
                                        throw new RuntimeException("Failed to sync user from Keycloak: " + email);
                                    }
                                } else {
                                    throw new RuntimeException("Failed to sync users from Keycloak");
                                }
                            } else {
                                throw new RuntimeException("User create failed: " + errorMsg);
                            }
                        } else {
                            savedUser = (User) userCreate.get("user");
                        }
                    }

                    // Build Employee
                    Employee employee = new Employee();
                    
                    // Check if employee already exists for this user
                    Optional<Employee> existingEmployee = employeeRepository.findByUserId(savedUser.getId());
                    if (existingEmployee.isEmpty()) {
                        // Also check by email as fallback
                        existingEmployee = employeeRepository.findByUserEmail(email);
                    }
                    if (existingEmployee.isPresent()) {
                        // Update existing employee record
                        employee = existingEmployee.get();
                        log.info("Updating existing employee for user: {}", email);
                    }
                    
                    employee.setUser(savedUser);
                    employee.setFirstName(firstName);
                    employee.setLastName(lastName);
                    employee.setPosition(safeString(row.get("position")));
                    employee.setDepartment(safeString(row.get("department")));
                    employee.setPhoneNumber(safeString(row.get("phoneNumber")));
                    employee.setAddress(safeString(row.get("address")));
                    employee.setCompany(safeString(row.get("company")));
                    employee.setDossierNumber(safeString(row.get("dossierNumber")));
                    employee.setMatriculeNumber(safeString(row.get("matriculeNumber")));

                    // Dates
                    String hireDateStr = safeString(row.get("hireDate"));
                    if (!hireDateStr.isEmpty()) {
                        employee.setHireDate(LocalDate.parse(hireDateStr));
                    }
                    String birthDateStr = safeString(row.get("birthDate"));
                    if (!birthDateStr.isEmpty()) {
                        employee.setBirthDate(LocalDate.parse(birthDateStr));
                    }

                    // Gender normalization
                    String gender = safeString(row.get("gender"));
                    if (!gender.isEmpty()) {
                        if (gender.equalsIgnoreCase("Homme") || gender.equalsIgnoreCase("male") || gender.equals("MALE")) {
                            employee.setGender("MALE");
                        } else if (gender.equalsIgnoreCase("Femme") || gender.equalsIgnoreCase("female") || gender.equals("FEMALE")) {
                            employee.setGender("FEMALE");
                        } else {
                            employee.setGender(gender);
                        }
                    }

                    if (existingEmployee.isPresent()) {
                        employeeService.updateEmployee(employee);
                        results.add(Map.of(
                            "email", email,
                            "status", "success",
                            "message", "Employee updated"
                        ));
                    } else {
                        employeeService.createEmployee(employee);
                        results.add(Map.of(
                            "email", email,
                            "status", "success",
                            "message", "Employee imported"
                        ));
                    }
                    successCount++;
                } catch (Exception ex) {
                    results.add(Map.of(
                        "email", row.getOrDefault("email", "unknown"),
                        "status", "error",
                        "message", ex.getMessage()
                    ));
                    errorCount++;
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", errorCount == 0);
            response.put("successCount", successCount);
            response.put("errorCount", errorCount);
            response.put("results", results);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error in bulk import", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private String safeString(Object v) {
        return v == null ? "" : v.toString().trim();
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        try {
            // This is a placeholder - you'll need to implement the actual user service integration
            log.info("User fetch requested for ID: {}", id);
            Map<String, Object> response = new HashMap<>();
            response.put("id", id);
            response.put("email", "user@example.com"); // Placeholder
            response.put("username", "user" + id); // Placeholder
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting user by ID: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Profile endpoint for RH users
    @GetMapping("/users/{keycloakUserId}/profile")
    public ResponseEntity<Map<String, Object>> getKeycloakUserProfile(@PathVariable String keycloakUserId) {
        try {
            log.info("Getting profile for Keycloak user: {}", keycloakUserId);
            
            // First, try to find the user in our database by Keycloak ID
            User user = userService.findByKeycloakId(keycloakUserId);
            if (user != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                Map<String, Object> profile = new HashMap<>();
                profile.put("id", user.getId());
                profile.put("username", user.getUsername());
                profile.put("email", user.getEmail());
                profile.put("firstName", user.getEmployee() != null ? user.getEmployee().getFirstName() : "");
                profile.put("lastName", user.getEmployee() != null ? user.getEmployee().getLastName() : "");
                profile.put("gender", user.getGender());
                profile.put("birthDate", user.getBirthDate());
                profile.put("address", user.getAddress());
                profile.put("company", user.getCompany());
                profile.put("hireDate", user.getHireDate());
                profile.put("profession", user.getProfession());
                profile.put("phoneNumber", user.getPhoneNumber());
                profile.put("department", user.getDepartment());
                profile.put("dossierNumber", user.getDossierNumber());
                profile.put("matriculeNumber", user.getMatriculeNumber());
                profile.put("enabled", user.isActive());
                profile.put("emailVerified", user.isEmailVerified());
                profile.put("lastLogin", user.getLastLogin());
                profile.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt() : LocalDateTime.now());
                profile.put("keycloakId", user.getKeycloakId());
                result.put("profile", profile);
                
                log.info("Returning user profile: {}", result);
                return ResponseEntity.ok(result);
            } else {
                // Fallback to empty profile
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                Map<String, Object> profile = new HashMap<>();
                profile.put("id", null);
                profile.put("username", "");
                profile.put("email", "");
                profile.put("firstName", "");
                profile.put("lastName", "");
                profile.put("gender", null);
                profile.put("address", null);
                profile.put("company", null);
                profile.put("hireDate", null);
                profile.put("profession", null);
                profile.put("phoneNumber", null);
                profile.put("department", null);
                profile.put("dossierNumber", null);
                profile.put("matriculeNumber", null);
                profile.put("enabled", true);
                profile.put("emailVerified", false);
                profile.put("lastLogin", null);
                profile.put("createdAt", LocalDateTime.now());
                profile.put("keycloakId", keycloakUserId);
                result.put("profile", profile);
                return ResponseEntity.ok(result);
            }
        } catch (Exception e) {
            log.error("Error getting user profile for Keycloak ID: {}", keycloakUserId, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Set or clear N+1 / N+2 managers for RH users
    @PutMapping("/employees/{id}/managers")
    public ResponseEntity<Map<String, Object>> updateEmployeeManagers(
            @PathVariable Long id,
            @RequestBody Map<String, Long> body) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                return ResponseEntity.notFound().build();
            }
            
            Long manager1Id = body.get("manager1Id");
            Long manager2Id = body.get("manager2Id");
            
            employee.setManager1(null);
            employee.setManager2(null);
            
            if (manager1Id != null) {
                Employee m1 = employeeService.getEmployeeById(manager1Id);
                if (m1 != null) {
                    employee.setManager1(m1);
                }
            }
            if (manager2Id != null) {
                Employee m2 = employeeService.getEmployeeById(manager2Id);
                if (m2 != null) {
                    employee.setManager2(m2);
                }
            }
            
            employeeService.updateEmployee(employee);
            
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Managers updated successfully");
            resp.put("manager1Id", employee.getManager1() != null ? employee.getManager1().getId() : null);
            resp.put("manager2Id", employee.getManager2() != null ? employee.getManager2().getId() : null);
            
            log.info("Updated managers for employee {}: manager1={}, manager2={}", 
                    id, employee.getManager1() != null ? employee.getManager1().getId() : null, 
                    employee.getManager2() != null ? employee.getManager2().getId() : null);
            
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            log.error("Error updating managers for employee: {}", id, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
