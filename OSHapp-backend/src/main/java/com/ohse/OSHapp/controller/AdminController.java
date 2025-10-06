package com.ohse.OSHapp.controller;

import com.ohse.OSHapp.model.Appointment;
import com.ohse.OSHapp.model.AppointmentDTO;
import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.model.EmployeeDTO;
import com.ohse.OSHapp.model.SystemLog;

import org.springframework.data.domain.Page;
import com.ohse.OSHapp.model.User;
import com.ohse.OSHapp.model.UserDTO;
import com.ohse.OSHapp.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import com.ohse.OSHapp.service.EmailService;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.stream.Collectors;
import com.ohse.OSHapp.repository.UserRepository;
import com.ohse.OSHapp.repository.EmployeeRepository;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final EmailService emailService;

    private final UserService userService;
    private final EmployeeService employeeService;
    private final AppointmentService appointmentService;
    private final NotificationService notificationService;
    private final AdminDashboardService adminDashboardService;
    private final KeycloakAdminService keycloakAdminService;
    private final SystemLogService systemLogService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${keycloak.auth-server-url:http://localhost:8080}")
    private String keycloakUrl;

    @Value("${keycloak.realm:oshapp}")
    private String realm;

    @Value("${keycloak.admin.username:admin}")
    private String adminUsername;

    @Value("${keycloak.admin.password:admin}")
    private String adminPassword;

    @Value("${keycloak.base-url:http://localhost:8080}")
    private String keycloakBaseUrl;

    // Keycloak proxy endpoints
    @GetMapping("/keycloak/users")
    public ResponseEntity<Object> getKeycloakUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer first,
            @RequestParam(required = false) Integer max) {
        try {
            // Use the same working approach as the /users endpoint
            String adminToken = getAdminTokenSimple();
            String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users";
            
            // Build query parameters
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
            if (search != null && !search.trim().isEmpty()) {
                builder.queryParam("search", search);
            }
            if (first != null) {
                builder.queryParam("first", first);
            }
            if (max != null) {
                builder.queryParam("max", max);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            ResponseEntity<Object[]> response = restTemplate.exchange(
                builder.toUriString(), HttpMethod.GET, entity, Object[].class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> users = new ArrayList<>();
                for (Object userObj : response.getBody()) {
                    Map<String, Object> user = (Map<String, Object>) userObj;
                    // Filter out sensitive information
                    Map<String, Object> safeUser = new HashMap<>();
                    safeUser.put("id", user.get("id"));
                    safeUser.put("username", user.get("username"));
                    safeUser.put("email", user.get("email"));
                    safeUser.put("firstName", user.get("firstName"));
                    safeUser.put("lastName", user.get("lastName"));
                    safeUser.put("enabled", user.get("enabled"));
                    safeUser.put("emailVerified", user.get("emailVerified"));
                    safeUser.put("createdTimestamp", user.get("createdTimestamp"));
                    users.add(safeUser);
                }
                return ResponseEntity.ok(users);
            }
            
            return ResponseEntity.ok(new ArrayList<>());
        } catch (Exception e) {
            log.error("Error fetching Keycloak users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch users from Keycloak"));
        }
    }

    @GetMapping("/keycloak/users/count")
    public ResponseEntity<Object> getKeycloakUsersCount() {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/count", keycloakUrl, realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Integer> response = restTemplate.exchange(url, HttpMethod.GET, entity, Integer.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching Keycloak users count", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch users count from Keycloak"));
        }
    }

    @GetMapping("/keycloak/users/{userId}")
    public ResponseEntity<Object> getKeycloakUser(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.GET, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching Keycloak user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user from Keycloak"));
        }
    }

    @PostMapping("/keycloak/users")
    public ResponseEntity<Object> createKeycloakUser(@RequestBody Map<String, Object> userData) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users", keycloakUrl, realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(userData, headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.POST, entity, Object.class);
            
            // Extract user ID from Location header
            String locationHeader = response.getHeaders().getFirst("Location");
            String userId = null;
            if (locationHeader != null) {
                // Location header format: /admin/realms/{realm}/users/{userId}
                String[] parts = locationHeader.split("/");
                if (parts.length > 0) {
                    userId = parts[parts.length - 1];
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User created successfully");
            if (userId != null) {
                result.put("id", userId);
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (Exception e) {
            log.error("Error creating Keycloak user", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Failed to create user in Keycloak: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/keycloak/users/{userId}")
    public ResponseEntity<Object> updateKeycloakUser(@PathVariable String userId, @RequestBody Map<String, Object> userData) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(userData, headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error updating Keycloak user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update user in Keycloak"));
        }
    }

    @DeleteMapping("/keycloak/users/{userId}")
    public ResponseEntity<Object> deleteKeycloakUser(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.DELETE, entity, Object.class);
            
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting Keycloak user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete user from Keycloak"));
        }
    }

    @PutMapping("/keycloak/users/{userId}/execute-actions-email")
    public ResponseEntity<Object> executeActionsEmail(@PathVariable String userId, @RequestBody Map<String, Object> request) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/execute-actions-email", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error executing actions email for Keycloak user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to execute actions email for user in Keycloak"));
        }
    }

    @PutMapping("/keycloak/users/{userId}/send-verify-email")
    public ResponseEntity<Object> sendVerificationEmail(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/send-verify-email", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error sending verification email for Keycloak user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to send verification email for user in Keycloak"));
        }
    }

    @GetMapping("/keycloak/users/{userId}/role-mappings/realm")
    public ResponseEntity<Object> getUserRealmRoles(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/role-mappings/realm", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.GET, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching user realm roles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user realm roles from Keycloak"));
        }
    }

    @PostMapping("/keycloak/users/{userId}/role-mappings/realm")
    public ResponseEntity<Object> assignRealmRolesToUser(@PathVariable String userId, @RequestBody List<Map<String, Object>> roles) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/role-mappings/realm", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<List<Map<String, Object>>> entity = new HttpEntity<>(roles, headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.POST, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error assigning realm roles to user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to assign realm roles to user in Keycloak"));
        }
    }

    @DeleteMapping("/keycloak/users/{userId}/role-mappings/realm")
    public ResponseEntity<Object> removeRealmRolesFromUser(@PathVariable String userId, @RequestBody List<Map<String, Object>> roles) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/role-mappings/realm", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<List<Map<String, Object>>> entity = new HttpEntity<>(roles, headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error removing realm roles from user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to remove realm roles from user in Keycloak"));
        }
    }

    @PutMapping("/keycloak/users/{userId}/reset-password")
    public ResponseEntity<Object> resetUserPassword(@PathVariable String userId, @RequestBody Map<String, Object> request) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/reset-password", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error resetting user password", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to reset user password in Keycloak"));
        }
    }

    @GetMapping("/keycloak/users/{userId}/groups")
    public ResponseEntity<Object> getUserGroups(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/groups", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.GET, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching user groups", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user groups from Keycloak"));
        }
    }

    @PutMapping("/keycloak/users/{userId}/groups/{groupId}")
    public ResponseEntity<Object> addUserToGroup(@PathVariable String userId, @PathVariable String groupId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/groups/%s", keycloakUrl, realm, userId, groupId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error adding user to group", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to add user to group in Keycloak"));
        }
    }

    @DeleteMapping("/keycloak/users/{userId}/groups/{groupId}")
    public ResponseEntity<Object> removeUserFromGroup(@PathVariable String userId, @PathVariable String groupId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/groups/%s", keycloakUrl, realm, userId, groupId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.DELETE, entity, Object.class);
            
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error removing user from group", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to remove user from group in Keycloak"));
        }
    }

    @GetMapping("/keycloak/users/{userId}/sessions")
    public ResponseEntity<Object> getUserSessions(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/sessions", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.GET, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching user sessions", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user sessions from Keycloak"));
        }
    }

    @PutMapping("/keycloak/users/{userId}/logout")
    public ResponseEntity<Object> logoutUser(@PathVariable String userId) {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/users/%s/logout", keycloakUrl, realm, userId);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error logging out user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to logout user in Keycloak"));
        }
    }

    @GetMapping("/keycloak/roles")
    public ResponseEntity<Object> getKeycloakRoles() {
        try {
            String token = getKeycloakAdminToken();
            String url = String.format("%s/admin/realms/%s/roles", keycloakUrl, realm);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.GET, entity, Object.class);
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            log.error("Error fetching Keycloak roles", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch roles from Keycloak"));
        }
    }

    @GetMapping("/keycloak/stats")
    public ResponseEntity<Object> getKeycloakStats() {
        try {
            // Use the existing working /users endpoint approach
            ResponseEntity<List<Map<String, Object>>> usersResponse = getUsers(null, 0, 1000);
            
            // Get roles from the existing system
            ResponseEntity<List<Map<String, Object>>> rolesResponse = getAllRoles();
            
            // Calculate active users (enabled users)
            List<Map<String, Object>> users = usersResponse.getBody() != null ? usersResponse.getBody() : new ArrayList<>();
            long activeUsers = users.stream()
                .filter(user -> Boolean.TRUE.equals(user.get("enabled")))
                .count();
            
            long disabledUsers = users.stream()
                .filter(user -> Boolean.FALSE.equals(user.get("enabled")))
                .count();
            
            long pendingVerification = users.stream()
                .filter(user -> Boolean.FALSE.equals(user.get("emailVerified")))
                .count();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", users.size());
            stats.put("activeUsers", activeUsers);
            stats.put("disabledUsers", disabledUsers);
            stats.put("pendingVerification", pendingVerification);
            stats.put("totalRoles", rolesResponse.getBody() != null ? rolesResponse.getBody().size() : 0);
            stats.put("recentLogins", Math.min(activeUsers, 5)); // Simple recent logins count
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("Error fetching Keycloak stats", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch stats from Keycloak"));
        }
    }

    private String getKeycloakAdminToken() {
        return getAdminTokenSimple();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        return ResponseEntity.ok(adminDashboardService.getDashboardData());
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int first,
            @RequestParam(defaultValue = "100") int max) {
        try {
            // Use a simpler authentication method for admin operations
            String adminToken = getAdminTokenSimple();
            
            String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users";
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
            if (search != null && !search.trim().isEmpty()) {
                builder.queryParam("search", search);
            }
            builder.queryParam("first", first);
            builder.queryParam("max", max);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            ResponseEntity<Object[]> response = restTemplate.exchange(
                builder.toUriString(), HttpMethod.GET, entity, Object[].class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<Map<String, Object>> users = new ArrayList<>();
                for (Object userObj : response.getBody()) {
                    Map<String, Object> user = (Map<String, Object>) userObj;
                    String userId = (String) user.get("id");
                    
                    // Debug: Log available fields for first user
                    if (users.isEmpty()) {
                        log.info("Keycloak user fields available: {}", user.keySet());
                        log.info("Sample user data: {}", user);
                        
                        // Also test sessions endpoint for first user
                        try {
                            String sessionsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/sessions";
                            ResponseEntity<Object[]> sessionsResponse = restTemplate.exchange(
                                sessionsUrl, HttpMethod.GET, entity, Object[].class);
                            
                            if (sessionsResponse.getStatusCode().is2xxSuccessful() && sessionsResponse.getBody() != null) {
                                log.info("Sessions for first user: {}", sessionsResponse.getBody());
                            } else {
                                log.info("No sessions found for first user");
                            }
                        } catch (Exception e) {
                            log.info("Error fetching sessions for first user: {}", e.getMessage());
                        }
                        
                        // Also test events endpoint for first user
                        try {
                            String eventsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/events?user=" + userId + "&type=LOGIN&max=5";
                            ResponseEntity<Object[]> eventsResponse = restTemplate.exchange(
                                eventsUrl, HttpMethod.GET, entity, Object[].class);
                            
                            if (eventsResponse.getStatusCode().is2xxSuccessful() && eventsResponse.getBody() != null) {
                                log.info("Login events for first user: {}", eventsResponse.getBody());
                            } else {
                                log.info("No login events found for first user");
                            }
                        } catch (Exception e) {
                            log.info("Error fetching events for first user: {}", e.getMessage());
                        }
                    }
                    
                    // Get user roles
                    List<String> roles = new ArrayList<>();
                    try {
                        String rolesUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";
                        ResponseEntity<Object[]> rolesResponse = restTemplate.exchange(
                            rolesUrl, HttpMethod.GET, entity, Object[].class);
                        
                        if (rolesResponse.getStatusCode().is2xxSuccessful() && rolesResponse.getBody() != null) {
                            for (Object roleObj : rolesResponse.getBody()) {
                                Map<String, Object> role = (Map<String, Object>) roleObj;
                                roles.add((String) role.get("name"));
                            }
                        }
                    } catch (Exception e) {
                        log.warn("Failed to fetch roles for user {}: {}", userId, e.getMessage());
                        // Default to EMPLOYEE role if roles can't be fetched
                        roles.add("EMPLOYEE");
                    }
                    
                    // Get federated identities for Google SSO detection
                    List<Map<String, Object>> federatedIdentities = new ArrayList<>();
                    try {
                        String fedIdentitiesUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/federated-identity";
                        ResponseEntity<Object[]> fedIdentitiesResponse = restTemplate.exchange(
                            fedIdentitiesUrl, HttpMethod.GET, entity, Object[].class);
                        
                        if (fedIdentitiesResponse.getStatusCode().is2xxSuccessful() && fedIdentitiesResponse.getBody() != null) {
                            for (Object fedIdentityObj : fedIdentitiesResponse.getBody()) {
                                Map<String, Object> fedIdentity = (Map<String, Object>) fedIdentityObj;
                                federatedIdentities.add(fedIdentity);
                            }
                        }
                    } catch (Exception e) {
                        log.debug("No federated identities found for user {}: {}", userId, e.getMessage());
                    }
                    
                    // Filter out sensitive information and add required fields
                    Map<String, Object> safeUser = new HashMap<>();
                    safeUser.put("id", userId);
                    safeUser.put("username", user.get("username"));
                    safeUser.put("email", user.get("email"));
                    safeUser.put("firstName", user.get("firstName"));
                    safeUser.put("lastName", user.get("lastName"));
                    safeUser.put("enabled", user.get("enabled"));
                    safeUser.put("emailVerified", user.get("emailVerified"));
                    // Try to get created timestamp from Keycloak
                    if (user.get("createdTimestamp") != null) {
                        safeUser.put("createdAt", user.get("createdTimestamp"));
                    } else {
                        // Fallback to current time if not available
                        safeUser.put("createdAt", System.currentTimeMillis());
                    }
                    safeUser.put("roles", roles);
                    safeUser.put("federatedIdentities", federatedIdentities);
                    
                    // Add optional fields if they exist
                    if (user.get("attributes") != null) {
                        Map<String, Object> attributes = (Map<String, Object>) user.get("attributes");
                        if (attributes.get("phoneNumber") != null) {
                            List<String> phoneNumbers = (List<String>) attributes.get("phoneNumber");
                            if (!phoneNumbers.isEmpty()) {
                                safeUser.put("phoneNumber", phoneNumbers.get(0));
                            }
                        }
                        if (attributes.get("address") != null) {
                            List<String> addresses = (List<String>) attributes.get("address");
                            if (!addresses.isEmpty()) {
                                safeUser.put("address", addresses.get(0));
                            }
                        }
                        if (attributes.get("department") != null) {
                            List<String> departments = (List<String>) attributes.get("department");
                            if (!departments.isEmpty()) {
                                safeUser.put("department", departments.get(0));
                            }
                        }
                        if (attributes.get("position") != null) {
                            List<String> positions = (List<String>) attributes.get("position");
                            if (!positions.isEmpty()) {
                                safeUser.put("position", positions.get(0));
                            }
                        }
                        // Check for last login in attributes
                        if (attributes.get("lastLogin") != null) {
                            List<String> lastLogins = (List<String>) attributes.get("lastLogin");
                            if (!lastLogins.isEmpty()) {
                                safeUser.put("lastLoginTimestamp", lastLogins.get(0));
                                log.debug("Found last login in attributes for user {}: {}", userId, lastLogins.get(0));
                            }
                        }
                    }
                    
                    // Try to get last login from our database
                    try {
                        User localUser = userService.findByKeycloakId(userId);
                        if (localUser != null && localUser.getLastLogin() != null) {
                            safeUser.put("lastLogin", localUser.getLastLogin().toString());
                        }
                        
                        // Add gender from local database
                        if (localUser != null && localUser.getGender() != null && !localUser.getGender().isEmpty()) {
                            safeUser.put("gender", localUser.getGender());
                            log.info("User {} has gender: '{}'", localUser.getEmail(), localUser.getGender());
                        } else if (localUser != null) {
                            // If gender is null or empty, set a default gender
                            String defaultGender = getRandomGender();
                            localUser.setGender(defaultGender);
                            userRepository.save(localUser);
                            safeUser.put("gender", defaultGender);
                            log.info("Set default gender '{}' for user: {}", defaultGender, localUser.getEmail());
                        }
                        
                        // Also try to get last login from system logs
                        try {
                            List<SystemLog> loginLogs = systemLogService.getLogsByUser(userId, 1);
                            if (!loginLogs.isEmpty()) {
                                SystemLog lastLoginLog = loginLogs.get(0);
                                if (lastLoginLog.getMessage().contains("User login successful")) {
                                    safeUser.put("lastLoginTimestamp", lastLoginLog.getCreatedAt().toString());
                                    log.debug("Found last login from system logs for user {}: {}", userId, lastLoginLog.getCreatedAt());
                                }
                            }
                        } catch (Exception e) {
                            log.debug("No login logs found for user {}: {}", userId, e.getMessage());
                        }
                        
                        // Update last login if user has recent activity (simple heuristic)
                        if (localUser != null) {
                            // Check if user has been active in the last 24 hours
                            try {
                                List<SystemLog> recentLogs = systemLogService.getLogsByUser(userId, 10);
                                if (!recentLogs.isEmpty()) {
                                    SystemLog mostRecentLog = recentLogs.get(0);
                                    // If the most recent log is within the last 24 hours, update last login
                                    if (mostRecentLog   .getCreatedAt().isAfter(java.time.LocalDateTime.now().minusHours(24))) {
                                        localUser.setLastLogin(mostRecentLog.getCreatedAt());
                                        userRepository.save(localUser);
                                        safeUser.put("lastLogin", localUser.getLastLogin().toString());
                                        log.debug("Updated last login for user {}: {}", userId, localUser.getLastLogin());
                                    }
                                }
                            } catch (Exception e) {
                                log.debug("Error updating last login for user {}: {}", userId, e.getMessage());
                            }
                        }
                    } catch (Exception e) {
                        log.debug("No local user found for Keycloak ID: {}", userId);
                    }
                    
                    // Also try to get last login from Keycloak directly
                    if (user.get("lastLoginTimestamp") != null) {
                        safeUser.put("lastLoginTimestamp", user.get("lastLoginTimestamp"));
                    }
                    if (user.get("lastLogin") != null) {
                        safeUser.put("lastLogin", user.get("lastLogin"));
                    }
                    
                    // Try to get last login from user sessions
                    try {
                        String sessionsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/sessions";
                        ResponseEntity<Object[]> sessionsResponse = restTemplate.exchange(
                            sessionsUrl, HttpMethod.GET, entity, Object[].class);
                        
                        if (sessionsResponse.getStatusCode().is2xxSuccessful() && sessionsResponse.getBody() != null) {
                            Object[] sessions = sessionsResponse.getBody();
                            if (sessions.length > 0) {
                                // Get the most recent session
                                Map<String, Object> latestSession = (Map<String, Object>) sessions[0];
                                if (latestSession.get("lastAccess") != null) {
                                    safeUser.put("lastLoginTimestamp", latestSession.get("lastAccess"));
                                    log.debug("Found last login from sessions for user {}: {}", userId, latestSession.get("lastAccess"));
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.debug("No sessions found for user {}: {}", userId, e.getMessage());
                    }
                    
                    // Try to get last login from user events (more reliable method)
                    try {
                        String eventsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/events?user=" + userId + "&type=LOGIN&max=1";
                        ResponseEntity<Object[]> eventsResponse = restTemplate.exchange(
                            eventsUrl, HttpMethod.GET, entity, Object[].class);
                        
                        if (eventsResponse.getStatusCode().is2xxSuccessful() && eventsResponse.getBody() != null) {
                            Object[] events = eventsResponse.getBody();
                            if (events.length > 0) {
                                Map<String, Object> latestEvent = (Map<String, Object>) events[0];
                                if (latestEvent.get("time") != null) {
                                    safeUser.put("lastLoginTimestamp", latestEvent.get("time"));
                                    log.debug("Found last login from events for user {}: {}", userId, latestEvent.get("time"));
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.debug("No login events found for user {}: {}", userId, e.getMessage());
                    }
                    
                    // Add employee profile data from database
                    try {
                        User localUser = userService.findByKeycloakId(userId);
                        if (localUser != null) {
                            Optional<Employee> employeeOpt = employeeRepository.findByUserId(localUser.getId());
                            if (employeeOpt.isPresent()) {
                                Employee employee = employeeOpt.get();
                                safeUser.put("dossierNumber", employee.getEmployeeId());
                                safeUser.put("birthDate", employee.getBirthDate() != null ? employee.getBirthDate().toString() : null);
                                safeUser.put("address", employee.getAddress());
                                safeUser.put("company", "OHSE Capital");
                                safeUser.put("hireDate", employee.getHireDate() != null ? employee.getHireDate().toString() : null);
                                safeUser.put("profession", employee.getPosition());
                                safeUser.put("phoneNumber", employee.getPhoneNumber());
                                safeUser.put("department", employee.getDepartment());
                                safeUser.put("city", employee.getCity());
                                safeUser.put("zipCode", employee.getZipCode());
                                safeUser.put("country", employee.getCountry());
                                safeUser.put("birthPlace", employee.getBirthPlace());
                                safeUser.put("nationality", employee.getNationality());
                                safeUser.put("profileCompleted", employee.isProfileCompleted());
                                safeUser.put("medicalFitnessStatus", employee.getMedicalFitnessStatus());
                            }
                        }
                    } catch (Exception e) {
                        log.error("Error fetching employee data for user {}: {}", userId, e.getMessage(), e);
                    }
                    
                    users.add(safeUser);
                }
                return ResponseEntity.ok(users);
            }
            
            return ResponseEntity.ok(new ArrayList<>());
        } catch (Exception e) {
            log.error("Error fetching users from Keycloak", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ArrayList<>());
        }
    }

    private String getAdminTokenSimple() {
        // Use master realm for admin authentication - this is more reliable
        String url = keycloakBaseUrl + "/realms/master/protocol/openid-connect/token";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        // Use admin-cli client with password grant type
        String body = "grant_type=password&client_id=admin-cli&username=" + adminUsername + "&password=" + adminPassword;
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return (String) response.getBody().get("access_token");
            }
        } catch (Exception e) {
            log.error("Failed to get admin token: " + e.getMessage(), e);
        }
        
        throw new RuntimeException("Failed to get admin token. Please check admin credentials and client configurations.");
    }

    @GetMapping("/test-auth")
    public ResponseEntity<Map<String, Object>> testAdminAuth() {
        try {
            String adminToken = getAdminTokenSimple();
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Admin authentication successful",
                "token", adminToken.substring(0, Math.min(20, adminToken.length())) + "..."
            ));
        } catch (Exception e) {
            log.error("Admin authentication test failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "status", "error",
                    "message", "Admin authentication failed: " + e.getMessage()
                ));
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            if (user.getGender() == null || user.getGender().isEmpty()) {
                String defaultGender = getRandomGender();
                user.setGender(defaultGender);
                userRepository.save(user);
                log.info("Set default gender '{}' for user: {} (getUserById)", defaultGender, user.getEmail());
            }
            Map<String, Object> result = userService.getUserProfile(id);
            result.put("gender", user.getGender());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error getting user by ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to get user", "message", e.getMessage()));
        }
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            String password = (String) request.get("password");
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) request.get("roles");
            
            // Create user in Keycloak and local database
            Map<String, Object> result = userService.createUser(email, password, roles);
            
            if ((Boolean) result.get("success")) {
                // If user creation was successful, update the profile with additional data
                User user = userService.getUserByEmail(email);
                if (user != null) {
                    // Extract profile data from request
                    Map<String, Object> profileData = new HashMap<>();
                    profileData.put("firstName", request.get("firstName"));
                    profileData.put("lastName", request.get("lastName"));
                    profileData.put("gender", request.get("gender"));
                    profileData.put("birthDate", request.get("birthDate"));
                    profileData.put("address", request.get("address"));
                    profileData.put("company", request.get("company"));
                    profileData.put("hireDate", request.get("hireDate"));
                    profileData.put("profession", request.get("profession"));
                    profileData.put("phoneNumber", request.get("phoneNumber"));
                    profileData.put("department", request.get("department"));
                    profileData.put("matriculeNumber", request.get("matriculeNumber"));
                    
                    // Update user profile with additional data
                    Map<String, Object> profileResult = userService.updateUserProfile(user.getId(), profileData);
                    if ((Boolean) profileResult.get("success")) {
                        result.put("message", "User created successfully with complete profile");
                    } else {
                        result.put("message", "User created but profile update failed: " + profileResult.get("error"));
                    }
                }
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error creating user", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResult);
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        String email = (String) request.get("email");
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) request.get("roles");
        Boolean active = (Boolean) request.get("active");
        String password = (String) request.get("password");
        
        Map<String, Object> result = userService.updateUser(id, email, roles, active, password);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/users/complete/{keycloakUserId}")
    public ResponseEntity<Map<String, Object>> deleteUserComplete(@PathVariable String keycloakUserId) {
        try {
            // First, find the user in local database by Keycloak ID
            User localUser = userService.findByKeycloakId(keycloakUserId);
            
            if (localUser != null) {
                // Delete employee record first (due to foreign key constraint)
                Optional<Employee> employee = employeeRepository.findByUserId(localUser.getId());
                if (employee.isPresent()) {
                    employeeRepository.delete(employee.get());
                    log.info("Deleted employee record for user: {}", localUser.getEmail());
                }
                
                // Delete local user record
                userRepository.delete(localUser);
                log.info("Deleted local user record: {}", localUser.getEmail());
            }
            
            // Delete from Keycloak
            try {
                String token = getAdminTokenSimple();
                String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId;
                
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                HttpEntity<String> entity = new HttpEntity<>(headers);
                
                restTemplate.exchange(url, HttpMethod.DELETE, entity, Object.class);
                log.info("Deleted user from Keycloak: {}", keycloakUserId);
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "User deleted successfully from both Keycloak and local database"
                ));
            } catch (Exception e) {
                log.error("Failed to delete user from Keycloak: {}", keycloakUserId, e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "success", false,
                        "message", "User deleted from local database but failed to delete from Keycloak: " + e.getMessage()
                    ));
            }
        } catch (Exception e) {
            log.error("Error deleting user completely: {}", keycloakUserId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "message", "Error deleting user: " + e.getMessage()
                ));
        }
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

    // Set or clear N+1 / N+2 managers
    @PutMapping("/employees/{id}/managers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateEmployeeManagers(
            @PathVariable Long id,
            @RequestBody Map<String, Long> body) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            Long manager1Id = body.get("manager1Id");
            Long manager2Id = body.get("manager2Id");
            employee.setManager1(null);
            employee.setManager2(null);
            if (manager1Id != null) {
                Employee m1 = employeeService.getEmployeeById(manager1Id);
                employee.setManager1(m1);
            }
            if (manager2Id != null) {
                Employee m2 = employeeService.getEmployeeById(manager2Id);
                employee.setManager2(m2);
            }
            employeeService.updateEmployee(employee);
            Map<String, Object> resp = new java.util.HashMap<>();
            resp.put("success", true);
            resp.put("manager1Id", employee.getManager1() != null ? employee.getManager1().getId() : null);
            resp.put("manager2Id", employee.getManager2() != null ? employee.getManager2().getId() : null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
 
    private ResponseEntity<Map<String, Object>> buildEmployeeResponse(Employee employee) {
            // Return clean employee data without circular references
            Map<String, Object> employeeData = new HashMap<>();
            employeeData.put("id", employee.getId());
            employeeData.put("firstName", employee.getFirstName());
            employeeData.put("lastName", employee.getLastName());
            employeeData.put("position", employee.getPosition());
            employeeData.put("department", employee.getDepartment());
            employeeData.put("hireDate", employee.getHireDate());
            employeeData.put("cin", employee.getCin());
            employeeData.put("cnss", employee.getCnss());
            employeeData.put("phoneNumber", employee.getPhoneNumber());
            employeeData.put("address", employee.getAddress());
            employeeData.put("city", employee.getCity());
            employeeData.put("zipCode", employee.getZipCode());
            employeeData.put("country", employee.getCountry());
            employeeData.put("birthDate", employee.getBirthDate());
            employeeData.put("birthPlace", employee.getBirthPlace());
            employeeData.put("nationality", employee.getNationality());
            employeeData.put("employeeId", employee.getEmployeeId());
            employeeData.put("profileCompleted", employee.isProfileCompleted());
            employeeData.put("medicalFitnessStatus", employee.getMedicalFitnessStatus());
            employeeData.put("nextMedicalVisit", employee.getNextMedicalVisit());
            employeeData.put("lastMedicalVisitNotes", employee.getLastMedicalVisitNotes());
            
            // Add user ID if user exists
            if (employee.getUser() != null) {
                employeeData.put("userId", employee.getUser().getId());
            }
            
            return ResponseEntity.ok(employeeData);
    }

    @PostMapping("/employees")
    public ResponseEntity<Map<String, Object>> createEmployee(@RequestBody Employee employee) {
        try {
            Employee createdEmployee = employeeService.createEmployee(employee);
            
            // Return clean employee data without circular references
            Map<String, Object> employeeData = new HashMap<>();
            employeeData.put("id", createdEmployee.getId());
            employeeData.put("firstName", createdEmployee.getFirstName());
            employeeData.put("lastName", createdEmployee.getLastName());
            employeeData.put("position", createdEmployee.getPosition());
            employeeData.put("department", createdEmployee.getDepartment());
            employeeData.put("hireDate", createdEmployee.getHireDate());
            employeeData.put("cin", createdEmployee.getCin());
            employeeData.put("cnss", createdEmployee.getCnss());
            employeeData.put("phoneNumber", createdEmployee.getPhoneNumber());
            employeeData.put("address", createdEmployee.getAddress());
            employeeData.put("city", createdEmployee.getCity());
            employeeData.put("zipCode", createdEmployee.getZipCode());
            employeeData.put("country", createdEmployee.getCountry());
            employeeData.put("birthDate", createdEmployee.getBirthDate());
            employeeData.put("birthPlace", createdEmployee.getBirthPlace());
            employeeData.put("nationality", createdEmployee.getNationality());
            employeeData.put("employeeId", createdEmployee.getEmployeeId());
            employeeData.put("profileCompleted", createdEmployee.isProfileCompleted());
            employeeData.put("medicalFitnessStatus", createdEmployee.getMedicalFitnessStatus());
            employeeData.put("nextMedicalVisit", createdEmployee.getNextMedicalVisit());
            employeeData.put("lastMedicalVisitNotes", createdEmployee.getLastMedicalVisitNotes());
            
            // Add user ID if user exists
            if (createdEmployee.getUser() != null) {
                employeeData.put("userId", createdEmployee.getUser().getId());
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Employee created successfully");
            result.put("employee", employeeData);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error creating employee", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to create employee", "message", e.getMessage()));
        }
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<Map<String, Object>> updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        try {
            employee.setId(id);
            Employee updatedEmployee = employeeService.updateEmployee(employee);
            
            // Return clean employee data without circular references
            Map<String, Object> employeeData = new HashMap<>();
            employeeData.put("id", updatedEmployee.getId());
            employeeData.put("firstName", updatedEmployee.getFirstName());
            employeeData.put("lastName", updatedEmployee.getLastName());
            employeeData.put("position", updatedEmployee.getPosition());
            employeeData.put("department", updatedEmployee.getDepartment());
            employeeData.put("hireDate", updatedEmployee.getHireDate());
            employeeData.put("cin", updatedEmployee.getCin());
            employeeData.put("cnss", updatedEmployee.getCnss());
            employeeData.put("phoneNumber", updatedEmployee.getPhoneNumber());
            employeeData.put("address", updatedEmployee.getAddress());
            employeeData.put("city", updatedEmployee.getCity());
            employeeData.put("zipCode", updatedEmployee.getZipCode());
            employeeData.put("country", updatedEmployee.getCountry());
            employeeData.put("birthDate", updatedEmployee.getBirthDate());
            employeeData.put("birthPlace", updatedEmployee.getBirthPlace());
            employeeData.put("nationality", updatedEmployee.getNationality());
            employeeData.put("employeeId", updatedEmployee.getEmployeeId());
            employeeData.put("profileCompleted", updatedEmployee.isProfileCompleted());
            employeeData.put("medicalFitnessStatus", updatedEmployee.getMedicalFitnessStatus());
            employeeData.put("nextMedicalVisit", updatedEmployee.getNextMedicalVisit());
            employeeData.put("lastMedicalVisitNotes", updatedEmployee.getLastMedicalVisitNotes());
            
            // Add user ID if user exists
            if (updatedEmployee.getUser() != null) {
                employeeData.put("userId", updatedEmployee.getUser().getId());
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Employee updated successfully");
            result.put("employee", employeeData);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error updating employee", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to update employee", "message", e.getMessage()));
        }
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments() {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        List<AppointmentDTO> appointmentDTOs = appointments.stream()
                .map(AppointmentDTO::fromAppointment)
                .collect(Collectors.toList());
        return ResponseEntity.ok(appointmentDTOs);
    }

    @GetMapping("/appointments/stats")
    public ResponseEntity<Map<String, Object>> getAppointmentStats() {
        return ResponseEntity.ok(appointmentService.getAppointmentStats(null));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Map<String, Object>>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    @GetMapping("/system-stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        try {
            // Get Keycloak stats for user information
            ResponseEntity<List<Map<String, Object>>> usersResponse = getUsers(null, 0, 1000);
            ResponseEntity<List<Map<String, Object>>> rolesResponse = getAllRoles();
            
            List<Map<String, Object>> users = usersResponse.getBody() != null ? usersResponse.getBody() : new ArrayList<>();
            long activeUsers = users.stream()
                .filter(user -> Boolean.TRUE.equals(user.get("enabled")))
                .count();
            
            long disabledUsers = users.stream()
                .filter(user -> Boolean.FALSE.equals(user.get("enabled")))
                .count();
            
            long pendingVerification = users.stream()
                .filter(user -> Boolean.FALSE.equals(user.get("emailVerified")))
                .count();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", users.size());
            stats.put("activeUsers", activeUsers);
            stats.put("disabledUsers", disabledUsers);
            stats.put("pendingVerification", pendingVerification);
            stats.put("totalRoles", rolesResponse.getBody() != null ? rolesResponse.getBody().size() : 0);
            stats.put("recentLogins", Math.min(activeUsers, 5));
            
            // Add other system stats
            stats.put("totalEmployees", employeeService.getTotalEmployees());
            stats.put("totalAppointments", appointmentService.getTotalAppointments());
            stats.put("pendingAppointments", appointmentService.getPendingAppointmentsCount());
            stats.put("todayAppointments", appointmentService.getTodayAppointmentsCount());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("Error fetching system stats", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch system stats"));
        }
    }

    @PostMapping("/sync-keycloak")
    public ResponseEntity<Map<String, Object>> syncKeycloakUsers() {
        Map<String, Object> result = userService.syncKeycloakUsers();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/roles")
    public ResponseEntity<List<Map<String, Object>>> getAllRoles() {
        return ResponseEntity.ok(userService.getAllRoles());
    }

    @PostMapping("/roles")
    public ResponseEntity<Map<String, Object>> createRole(@RequestBody Map<String, String> request) {
        String roleName = request.get("name");
        Map<String, Object> createdRole = userService.createRole(roleName);
        return ResponseEntity.ok(createdRole);
    }

    @DeleteMapping("/roles/{roleName}")
    public ResponseEntity<Void> deleteRole(@PathVariable String roleName) {
        userService.deleteRole(roleName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/system-logs")
    public ResponseEntity<Map<String, Object>> getSystemLogs(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String username,
            @RequestParam(defaultValue = "20") int max,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            Map<String, Object> response = new HashMap<>();
            
            // Get logs with pagination
            Page<SystemLog> logsPage = systemLogService.getLogsWithPagination(page, max);
            
            // Apply filters if provided
            List<SystemLog> logs = logsPage.getContent();
            if (level != null && !level.isEmpty()) {
                logs = systemLogService.getLogsByLevel(level, max);
            } else if (category != null && !category.isEmpty()) {
                logs = systemLogService.getLogsByCategory(category, max);
            } else if (userId != null && !userId.isEmpty()) {
                logs = systemLogService.getLogsByUser(userId, max);
            } else if (username != null && !username.isEmpty()) {
                logs = systemLogService.getLogsByUser(username, max);
            }
            
            // Convert to DTO format
            List<Map<String, Object>> logsData = logs.stream().map(log -> {
                Map<String, Object> logData = new HashMap<>();
                logData.put("id", log.getId());
                logData.put("timestamp", log.getCreatedAt());
                logData.put("level", log.getLevel());
                logData.put("category", log.getCategory());
                logData.put("message", log.getMessage());
                logData.put("userId", log.getUserId());
                logData.put("username", log.getUsername());
                logData.put("ipAddress", log.getIpAddress());
                logData.put("userAgent", log.getUserAgent());
                logData.put("endpoint", log.getEndpoint());
                logData.put("httpMethod", log.getHttpMethod());
                logData.put("responseStatus", log.getResponseStatus());
                logData.put("executionTimeMs", log.getExecutionTimeMs());
                logData.put("details", log.getDetails());
                logData.put("sessionId", log.getSessionId());
                logData.put("requestId", log.getRequestId());
                return logData;
            }).toList();
            
            // Get statistics
            Map<String, Object> stats = systemLogService.getLogStatistics();
            
            response.put("logs", logsData);
            response.put("statistics", stats);
            response.put("totalElements", logsPage.getTotalElements());
            response.put("totalPages", logsPage.getTotalPages());
            response.put("currentPage", logsPage.getNumber());
            response.put("size", logsPage.getSize());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error fetching system logs: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch system logs");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @GetMapping("/analytics-logs")
    public ResponseEntity<Map<String, Object>> getAnalyticsAndLogs(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "20") int max,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String eventType) {
        try {
            String adminToken = getAdminTokenSimple();
            Map<String, Object> analyticsData = new HashMap<>();
            
            // Get basic analytics from existing services
            Map<String, Object> analytics = new HashMap<>();
            analytics.put("totalUsers", userService.getTotalUsers());
            analytics.put("activeUsers", userService.getActiveUsers());
            analytics.put("totalEmployees", employeeService.getTotalEmployees());
            analytics.put("totalAppointments", appointmentService.getTotalAppointments());
            analytics.put("pendingAppointments", appointmentService.getPendingAppointmentsCount());
            analytics.put("todayAppointments", appointmentService.getTodayAppointmentsCount());
            analyticsData.put("analytics", analytics);
            
            // Get simplified logs - only important events
            List<Map<String, Object>> logs = new ArrayList<>();
            
            // Get only recent Keycloak events (login, logout, user creation)
            String eventsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/events";
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(eventsUrl);
            builder.queryParam("max", Math.min(max, 20)); // Limit to 20 events max
            builder.queryParam("first", offset);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            ResponseEntity<Object[]> eventsResponse = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, entity, Object[].class);
            
            if (eventsResponse.getStatusCode().is2xxSuccessful() && eventsResponse.getBody() != null) {
                for (Object eventObj : eventsResponse.getBody()) {
                    Map<String, Object> event = (Map<String, Object>) eventObj;
                    String eventTypeStr = (String) event.get("type");
                    
                    // Only include important events
                    if (eventTypeStr != null && (
                        eventTypeStr.contains("LOGIN") || 
                        eventTypeStr.contains("LOGOUT") || 
                        eventTypeStr.contains("REGISTER") ||
                        eventTypeStr.contains("CREATE") ||
                        eventTypeStr.contains("DELETE")
                    )) {
                        Map<String, Object> logEntry = new HashMap<>();
                        logEntry.put("id", event.get("id"));
                        logEntry.put("timestamp", event.get("time"));
                        logEntry.put("action", eventTypeStr);
                        logEntry.put("userId", event.get("userId"));
                        logEntry.put("ipAddress", event.get("ipAddress"));
                        logEntry.put("status", "SUCCESS");
                        logs.add(logEntry);
                    }
                }
            }
            
            analyticsData.put("logs", logs);
            return ResponseEntity.ok(analyticsData);
        } catch (Exception e) {
            log.error("Error fetching analytics and logs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch analytics and logs"));
        }
    }




    @GetMapping("/user-details/{userId}")
    public ResponseEntity<Map<String, Object>> getUserDetails(@PathVariable String userId) {
        try {
            String adminToken = getAdminTokenSimple();
            String userUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            
            ResponseEntity<Map> userResponse = restTemplate.exchange(userUrl, HttpMethod.GET, entity, Map.class);
            
            if (userResponse.getStatusCode().is2xxSuccessful() && userResponse.getBody() != null) {
                Map<String, Object> user = userResponse.getBody();
                
                // Get user sessions
                String sessionsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/sessions";
                List<Map<String, Object>> sessions = new ArrayList<>();
                try {
                    ResponseEntity<Object[]> sessionsResponse = restTemplate.exchange(sessionsUrl, HttpMethod.GET, entity, Object[].class);
                    if (sessionsResponse.getStatusCode().is2xxSuccessful() && sessionsResponse.getBody() != null) {
                        for (Object sessionObj : sessionsResponse.getBody()) {
                            Map<String, Object> session = (Map<String, Object>) sessionObj;
                            sessions.add(session);
                        }
                    }
                } catch (Exception e) {
                    // User might not have active sessions
                }
                
                // Get user groups
                String groupsUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/groups";
                List<Map<String, Object>> groups = new ArrayList<>();
                try {
                    ResponseEntity<Object[]> groupsResponse = restTemplate.exchange(groupsUrl, HttpMethod.GET, entity, Object[].class);
                    if (groupsResponse.getStatusCode().is2xxSuccessful() && groupsResponse.getBody() != null) {
                        for (Object groupObj : groupsResponse.getBody()) {
                            Map<String, Object> group = (Map<String, Object>) groupObj;
                            groups.add(group);
                        }
                    }
                } catch (Exception e) {
                    // User might not be in any groups
                }
                
                Map<String, Object> userDetails = new HashMap<>();
                userDetails.put("user", user);
                userDetails.put("sessions", sessions);
                userDetails.put("groups", groups);
                userDetails.put("lastLogin", user.get("lastLoginTimestamp"));
                userDetails.put("createdAt", user.get("createdTimestamp"));
                userDetails.put("emailVerified", user.get("emailVerified"));
                userDetails.put("enabled", user.get("enabled"));
                
                return ResponseEntity.ok(userDetails);
            }
            
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error fetching user details", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user details"));
        }
    }





    @PostMapping("/notifications/send")
    public ResponseEntity<Map<String, Object>> sendNotification(@RequestBody Map<String, Object> request) {
        String title = (String) request.get("title");
        String message = (String) request.get("message");
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) request.get("roles");
        
        Map<String, Object> result = notificationService.sendNotificationToRoles(title, message, roles);
        return ResponseEntity.ok(result);
    }
    
    // Profile management endpoints
    @GetMapping("/users/{userId}/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(@PathVariable Long userId) {
        try {
            Map<String, Object> result = userService.getUserProfile(userId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error getting user profile: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to get user profile");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @PutMapping("/users/{userId}/profile")
    public ResponseEntity<Map<String, Object>> updateUserProfile(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> profileData) {
        try {
            Map<String, Object> result = userService.updateUserProfile(userId, profileData);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error updating user profile: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to update user profile");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Keycloak UUID-based profile endpoints
    @GetMapping("/keycloak/users/{keycloakUserId}/profile")
    public ResponseEntity<Map<String, Object>> getKeycloakUserProfile(@PathVariable String keycloakUserId) {
        try {
            log.info("Getting profile for Keycloak user: {}", keycloakUserId);
            
            // First, try to find the user in our database by Keycloak ID
            User user = userService.findByKeycloakId(keycloakUserId);
            if (user != null) {
                if (user.getGender() == null || user.getGender().isEmpty()) {
                    String defaultGender = getRandomGender();
                    user.setGender(defaultGender);
                    userRepository.save(user);
                    log.info("Set default gender '{}' for user: {} (getKeycloakUserProfile)", defaultGender, user.getEmail());
                }
                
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
                // If user doesn't exist in our database, try to get data from Keycloak directly
                try {
                    String adminToken = getAdminTokenSimple();
                    String keycloakUserUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId;
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setBearerAuth(adminToken);
                    HttpEntity<Void> entity = new HttpEntity<>(headers);
                    
                    ResponseEntity<Map> keycloakResponse = restTemplate.exchange(
                        keycloakUserUrl, HttpMethod.GET, entity, Map.class);
                    
                    if (keycloakResponse.getStatusCode().is2xxSuccessful() && keycloakResponse.getBody() != null) {
                        Map<String, Object> keycloakUser = keycloakResponse.getBody();
                        
                        Map<String, Object> result = new HashMap<>();
                        result.put("success", true);
                        Map<String, Object> profile = new HashMap<>();
                        profile.put("id", null);
                        profile.put("username", keycloakUser.get("username"));
                        profile.put("email", keycloakUser.get("email"));
                        profile.put("firstName", keycloakUser.get("firstName"));
                        profile.put("lastName", keycloakUser.get("lastName"));
                        profile.put("gender", getRandomGender());
                        profile.put("birthDate", null);
                        profile.put("address", null);
                        profile.put("company", null);
                        profile.put("hireDate", null);
                        profile.put("profession", null);
                        profile.put("phoneNumber", null);
                        profile.put("department", null);
                        profile.put("dossierNumber", null);
                        profile.put("matriculeNumber", null);
                        profile.put("enabled", keycloakUser.get("enabled"));
                        profile.put("emailVerified", keycloakUser.get("emailVerified"));
                        profile.put("lastLogin", keycloakUser.get("lastLoginTimestamp"));
                        profile.put("createdAt", keycloakUser.get("createdTimestamp"));
                        profile.put("keycloakId", keycloakUserId);
                        result.put("profile", profile);
                        return ResponseEntity.ok(result);
                    }
                } catch (Exception e) {
                    log.debug("Could not fetch user from Keycloak: {}", e.getMessage());
                }
                
                // Fallback to empty profile
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                Map<String, Object> profile = new HashMap<>();
                profile.put("id", null);
                profile.put("username", "");
                profile.put("email", "");
                profile.put("firstName", "");
                profile.put("lastName", "");
                profile.put("gender", getRandomGender());
                profile.put("birthDate", null);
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
            log.error("Error getting Keycloak user profile: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to get user profile");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @PutMapping("/keycloak/users/{keycloakUserId}/profile")
    public ResponseEntity<Map<String, Object>> updateKeycloakUserProfile(
            @PathVariable String keycloakUserId,
            @RequestBody Map<String, Object> profileData) {
        try {
            log.info("Updating profile for Keycloak user: {}", keycloakUserId);
            log.info("Profile data received: {}", profileData);
            log.info("Gender value in profile data: {}", profileData.get("gender"));
            log.info("Matricule number in profile data: {}", profileData.get("matriculeNumber"));
            
            // First, try to find the user in our database by Keycloak ID
            User user = userService.findByKeycloakId(keycloakUserId);
            if (user != null) {
                Map<String, Object> result = userService.updateUserProfile(user.getId(), profileData);
                return ResponseEntity.ok(result);
            } else {
                // If user doesn't exist in our database, create a new user entry
                Map<String, Object> result = userService.createUserProfileFromKeycloak(keycloakUserId, profileData);
                return ResponseEntity.ok(result);
            }
        } catch (Exception e) {
            log.error("Error updating Keycloak user profile: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to update user profile");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PatchMapping("/users/{keycloakUserId}/status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(
            @PathVariable String keycloakUserId,
            @RequestBody Map<String, Object> request) {
        try {
            Boolean enabled = (Boolean) request.get("enabled");
            if (enabled == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "enabled field is required");
                return ResponseEntity.badRequest().body(error);
            }

            // Update user status in Keycloak directly
            String adminToken = getAdminTokenSimple();
            String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId;
            
            Map<String, Object> keycloakUpdate = new HashMap<>();
            keycloakUpdate.put("enabled", enabled);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(keycloakUpdate, headers);
            
            restTemplate.exchange(url, HttpMethod.PUT, entity, Object.class);

            // Update local user status if user exists in our database
            User user = userService.findByKeycloakId(keycloakUserId);
            if (user != null) {
                user.setActive(enabled);
                userService.updateUser(user.getId(), user.getEmail(), new ArrayList<>(user.getKeycloakRoles()), enabled, null);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User status updated successfully");
            result.put("enabled", enabled);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Error toggling user status", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/users/{keycloakUserId}/reset-password")
    public ResponseEntity<Map<String, Object>> resetUserPasswordAdmin(
            @PathVariable String keycloakUserId) {
        try {
            // Get admin token
            String adminToken = getAdminTokenSimple();
            
            // Get user details first
            String getUserUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId;
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            ResponseEntity<Map> userResponse = restTemplate.exchange(getUserUrl, HttpMethod.GET, 
                new HttpEntity<>(headers), Map.class);
            
            if (!userResponse.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "User not found"));
            }
            
            Map<String, Object> user = userResponse.getBody();
            String userEmail = (String) user.get("email");
            String userName = (String) user.get("firstName") + " " + (String) user.get("lastName");
            
            // Send email notification using our EmailService
            boolean emailSent = false;
            if (userEmail != null && !userEmail.trim().isEmpty()) {
                emailSent = emailService.sendPasswordResetNotification(userEmail, userName);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            if (emailSent) {
                result.put("message", "Password reset notification sent to " + userName + " at " + userEmail);
            } else {
                result.put("message", "Password reset notification sent to " + userName);
            }
            return ResponseEntity.ok(result);
                
        } catch (HttpClientErrorException e) {
            log.error("HTTP client error resetting user password: {}", e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("success", false, "message", "Error: " + e.getMessage()));
        } catch (HttpServerErrorException e) {
            log.error("HTTP server error resetting user password: {}", e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Keycloak server error. Please check email configuration."));
        } catch (Exception e) {
            log.error("Error resetting user password", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Error resetting password: " + e.getMessage()));
        }
    }

    @PostMapping("/users/bulk-import")
    public ResponseEntity<Map<String, Object>> bulkImportUsers(@RequestBody List<Map<String, Object>> usersData) {
        try {
            String adminToken = getAdminTokenSimple();
            List<Map<String, Object>> results = new ArrayList<>();
            int successCount = 0;
            int errorCount = 0;

            for (Map<String, Object> userData : usersData) {
                try {
                    // Create user in Keycloak
                    String url = keycloakBaseUrl + "/admin/realms/" + realm + "/users";
                    
                    Map<String, Object> keycloakUser = new HashMap<>();
                    keycloakUser.put("username", userData.get("username"));
                    keycloakUser.put("email", userData.get("email"));
                    keycloakUser.put("firstName", userData.get("firstName"));
                    keycloakUser.put("lastName", userData.get("lastName"));
                    keycloakUser.put("enabled", true);
                    keycloakUser.put("emailVerified", false); // Keep email not verified so user gets email verification flow
                    
                    // Always set a password so user can log in
                    String password = (String) userData.get("password");
                    if (password == null || password.trim().isEmpty()) {
                        password = "Welcome123!"; // Default password
                    }
                    Map<String, Object> credentials = new HashMap<>();
                    credentials.put("type", "password");
                    credentials.put("value", password);
                    credentials.put("temporary", false);
                    keycloakUser.put("credentials", List.of(credentials));

                    HttpHeaders headers = new HttpHeaders();
                    headers.setBearerAuth(adminToken);
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(keycloakUser, headers);

                    ResponseEntity<Map> response;
                    try {
                        response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
                    } catch (HttpClientErrorException e) {
                        if (e.getStatusCode().value() == 409) {
                            // User already exists
                            errorCount++;
                            results.add(Map.of(
                                "username", userData.get("username"),
                                "status", "error",
                                "message", "User already exists with email: " + userData.get("email") + ". Please delete the existing user first or use a different email."
                            ));
                            continue;
                        } else {
                            throw e;
                        }
                    }

                    if (response.getStatusCode().is2xxSuccessful()) {
                        // Get the created user ID from the Location header
                        String locationHeader = response.getHeaders().getFirst("Location");
                        String userId = null;
                        if (locationHeader != null) {
                            userId = locationHeader.substring(locationHeader.lastIndexOf("/") + 1);
                        }

                        // Assign roles if specified
                        if (userData.get("roles") != null && userId != null) {
                            List<String> roles = (List<String>) userData.get("roles");
                            for (String role : roles) {
                                try {
                                    // Get role ID first
                                    String rolesUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/roles/" + role;
                                    ResponseEntity<Map> roleResponse = restTemplate.exchange(rolesUrl, HttpMethod.GET, entity, Map.class);
                                    
                                    if (roleResponse.getStatusCode().is2xxSuccessful()) {
                                        Map<String, Object> roleData = roleResponse.getBody();
                                        List<Map<String, Object>> roleMappings = List.of(roleData);
                                        
                                        String userRolesUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";
                                        HttpEntity<List<Map<String, Object>>> roleEntity = new HttpEntity<>(roleMappings, headers);
                                        restTemplate.exchange(userRolesUrl, HttpMethod.POST, roleEntity, Void.class);
                                    }
                                } catch (Exception e) {
                                    log.warn("Failed to assign role {} to user {}: {}", role, userData.get("username"), e.getMessage());
                                }
                            }
                        }

                        // Set gender if missing or invalid
                        String gender = (String) userData.get("gender");
                        gender = normalizeGender(gender);
                        if (gender == null) {
                            gender = getRandomGender();
                            log.info("[BulkImport] Gender missing or invalid for user {}. Setting to {}.", userData.get("email"), gender);
                        }

                        // Create local user record
                        try {
                            // Check if user already exists
                            Optional<User> existingUser = userRepository.findByUsername((String) userData.get("username"));
                            
                            User localUser;
                            if (existingUser.isPresent()) {
                                // Update existing user
                                localUser = existingUser.get();
                                localUser.setEmail((String) userData.get("email"));
                                localUser.setKeycloakId(userId);
                                localUser.setActive(true);
                                localUser.setGender(gender);
                                localUser.setDossierNumber((String) userData.get("dossierNumber"));
                                localUser.setCompany((String) userData.get("company"));
                                localUser.setHireDate(userData.get("hireDate") != null && !((String)userData.get("hireDate")).isEmpty() ? 
                                    java.time.LocalDateTime.parse((String) userData.get("hireDate") + "T00:00:00") : null);
                                localUser.setProfession((String) userData.get("profession"));
                                localUser.setPhoneNumber((String) userData.get("phoneNumber"));
                                localUser.setDepartment((String) userData.get("department"));
                                localUser.setAddress((String) userData.get("address"));
                                localUser.setBirthDate(userData.get("birthDate") != null && !((String)userData.get("birthDate")).isEmpty() ? 
                                    java.time.LocalDateTime.parse((String) userData.get("birthDate") + "T00:00:00") : null);
                                
                                // Handle matricule number
                                String matriculeNumber = (String) userData.get("matriculeNumber");
                                if (matriculeNumber != null && !matriculeNumber.trim().isEmpty()) {
                                    // Check if matricule number already exists for another user
                                    Optional<User> existingUserWithMatricule = userRepository.findByMatriculeNumber(matriculeNumber.trim());
                                    if (existingUserWithMatricule.isPresent() && !existingUserWithMatricule.get().getId().equals(localUser.getId())) {
                                        log.warn("[BulkImport] Matricule number '{}' already exists for user: {}", matriculeNumber, existingUserWithMatricule.get().getEmail());
                                    } else {
                                        localUser.setMatriculeNumber(matriculeNumber.trim());
                                        log.info("[BulkImport] Updated matricule number to '{}' for user: {}", matriculeNumber, localUser.getEmail());
                                    }
                                }
                                
                                log.info("[BulkImport] Updated existing user: {}", localUser.getEmail());
                            } else {
                                // Create new user
                                // Validate matricule number uniqueness for new users
                                String matriculeNumber = (String) userData.get("matriculeNumber");
                                if (matriculeNumber != null && !matriculeNumber.trim().isEmpty()) {
                                    Optional<User> existingUserWithMatricule = userRepository.findByMatriculeNumber(matriculeNumber.trim());
                                    if (existingUserWithMatricule.isPresent()) {
                                        log.warn("[BulkImport] Matricule number '{}' already exists for user: {}. Skipping matricule number assignment.", 
                                            matriculeNumber, existingUserWithMatricule.get().getEmail());
                                        matriculeNumber = null; // Don't assign this matricule number
                                    }
                                }
                                
                                // Auto-generate matricule number if not provided or invalid
                                if (matriculeNumber == null || matriculeNumber.trim().isEmpty()) {
                                    matriculeNumber = "MAT-" + System.currentTimeMillis();
                                    log.info("[BulkImport] Auto-generated matricule number '{}' for user: {}", matriculeNumber, userData.get("email"));
                                }
                                
                                localUser = User.builder()
                                    .username((String) userData.get("username"))
                                    .email((String) userData.get("email"))
                                    .keycloakId(userId)
                                    .active(true)
                                    .gender(gender)
                                    .dossierNumber((String) userData.get("dossierNumber"))
                                    .matriculeNumber(matriculeNumber)
                                    .company((String) userData.get("company"))
                                    .hireDate(userData.get("hireDate") != null && !((String)userData.get("hireDate")).isEmpty() ? 
                                        java.time.LocalDateTime.parse((String) userData.get("hireDate") + "T00:00:00") : null)
                                    .profession((String) userData.get("profession"))
                                    .phoneNumber((String) userData.get("phoneNumber"))
                                    .department((String) userData.get("department"))
                                    .address((String) userData.get("address"))
                                    .birthDate(userData.get("birthDate") != null && !((String)userData.get("birthDate")).isEmpty() ? 
                                        java.time.LocalDateTime.parse((String) userData.get("birthDate") + "T00:00:00") : null)
                                    .build();
                                log.info("[BulkImport] Created new user: {}", localUser.getEmail());
                            }
                            
                            userRepository.save(localUser);
                            log.info("[BulkImport] Saved user: {}", localUser.getEmail());

                            // Check if employee profile already exists
                            Optional<Employee> existingEmployee = employeeRepository.findByUserId(localUser.getId());
                            
                            if (existingEmployee.isPresent()) {
                                // Update existing employee
                                Employee employee = existingEmployee.get();
                                employee.setFirstName((String) userData.get("firstName"));
                                employee.setLastName((String) userData.get("lastName"));
                                employee.setPhoneNumber((String) userData.get("phoneNumber"));
                                employee.setDepartment((String) userData.get("department"));
                                employee.setPosition((String) userData.get("profession"));
                                employee.setEmployeeId(userData.get("dossierNumber") != null ? 
                                    (String) userData.get("dossierNumber") : "OHSE-" + System.currentTimeMillis());
                                employee.setAddress((String) userData.get("address"));
                                employee.setHireDate(userData.get("hireDate") != null && !((String)userData.get("hireDate")).isEmpty() ? 
                                    java.time.LocalDate.parse((String) userData.get("hireDate")) : null);
                                employee.setBirthDate(userData.get("birthDate") != null && !((String)userData.get("birthDate")).isEmpty() ? 
                                    java.time.LocalDate.parse((String) userData.get("birthDate")) : null);
                                employeeRepository.save(employee);
                                log.info("[BulkImport] Updated existing employee for user: {}", localUser.getEmail());
                            } else {
                                // Create new employee profile
                                Employee employee = Employee.builder()
                                    .user(localUser)
                                    .firstName((String) userData.get("firstName"))
                                    .lastName((String) userData.get("lastName"))
                                    .phoneNumber((String) userData.get("phoneNumber"))
                                    .department((String) userData.get("department"))
                                    .position((String) userData.get("profession"))
                                    .employeeId(userData.get("dossierNumber") != null ? 
                                        (String) userData.get("dossierNumber") : "OHSE-" + System.currentTimeMillis())
                                    .address((String) userData.get("address"))
                                    .hireDate(userData.get("hireDate") != null && !((String)userData.get("hireDate")).isEmpty() ? 
                                        java.time.LocalDate.parse((String) userData.get("hireDate")) : null)
                                    .birthDate(userData.get("birthDate") != null && !((String)userData.get("birthDate")).isEmpty() ? 
                                        java.time.LocalDate.parse((String) userData.get("birthDate")) : null)
                                    .build();
                                employeeRepository.save(employee);
                                log.info("[BulkImport] Created new employee for user: {}", localUser.getEmail());
                            }
                        } catch (Exception e) {
                            log.warn("Failed to create/update local user record for {}: {}", userData.get("username"), e.getMessage());
                        }

                        successCount++;
                        results.add(Map.of(
                            "username", userData.get("username"),
                            "status", "success",
                            "message", "User created successfully"
                        ));
                    } else {
                        errorCount++;
                        results.add(Map.of(
                            "username", userData.get("username"),
                            "status", "error",
                            "message", "Failed to create user in Keycloak"
                        ));
                    }
                } catch (Exception e) {
                    errorCount++;
                    results.add(Map.of(
                        "username", userData.get("username"),
                        "status", "error",
                        "message", "Error: " + e.getMessage()
                    ));
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("totalProcessed", usersData.size());
            result.put("successCount", successCount);
            result.put("errorCount", errorCount);
            result.put("results", results);
            result.put("message", String.format("Bulk import completed. %d successful, %d failed", successCount, errorCount));

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            log.error("Error in bulk import", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Error during bulk import: " + e.getMessage()));
        }
    }

    private String getRandomGender() {
        String[] genders = {"MALE", "FEMALE", "OTHER"};
        return genders[(int) (Math.random() * genders.length)];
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

    @PostMapping("/users/fix-gender")
    public ResponseEntity<Map<String, Object>> fixAllUsersGender() {
        try {
            log.info("Starting to fix gender for all users...");
            
            List<User> allUsers = userRepository.findAll();
            int fixedCount = 0;
            int normalizedCount = 0;
            int totalUsers = allUsers.size();
            
            for (User user : allUsers) {
                String originalGender = user.getGender();
                String normalizedGender = normalizeGender(originalGender);
                
                if (normalizedGender == null) {
                    // User has invalid or missing gender, assign random
                    String defaultGender = getRandomGender();
                    user.setGender(defaultGender);
                    userRepository.save(user);
                    fixedCount++;
                    log.info("Fixed gender for user {}: {} -> {}", user.getEmail(), originalGender, defaultGender);
                } else if (!normalizedGender.equals(originalGender)) {
                    // User has gender that needs normalization
                    log.info("Normalized gender for user {}: {} -> {}", user.getEmail(), originalGender, normalizedGender);
                    user.setGender(normalizedGender);
                    userRepository.save(user);
                    normalizedCount++;
                }
            }
            
            log.info("Gender fix completed. Fixed {} users with invalid gender, normalized {} users, out of {} total users.", 
                    fixedCount, normalizedCount, totalUsers);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", String.format("Fixed gender for %d users with invalid gender, normalized %d users, out of %d total users", 
                    fixedCount, normalizedCount, totalUsers));
            result.put("fixedCount", fixedCount);
            result.put("normalizedCount", normalizedCount);
            result.put("totalUsers", totalUsers);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Error fixing user genders", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to fix user genders");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/sync-data")
    public ResponseEntity<Map<String, Object>> syncData() {
        try {
            log.info("Starting data sync between admin and RH views...");
            
            // Sync users from Keycloak to local database
            Map<String, Object> syncResult = userService.syncKeycloakUsers();
            
            if ((Boolean) syncResult.getOrDefault("success", false)) {
                log.info("Data sync completed successfully");
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Data synchronized successfully between admin and RH views",
                    "syncedUsers", syncResult.getOrDefault("syncedUsers", 0)
                ));
            } else {
                log.error("Data sync failed: {}", syncResult.get("message"));
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "success", false,
                        "message", "Failed to sync data: " + syncResult.get("message")
                    ));
            }
        } catch (Exception e) {
            log.error("Error during data sync", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "success", false,
                    "message", "Error during data sync: " + e.getMessage()
                ));
        }
    }
}
