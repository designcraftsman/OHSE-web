package com.ohse.OSHapp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import com.ohse.OSHapp.service.EmailService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final EmailService emailService;

    @Value("${keycloak.auth-server-url:http://localhost:8080}")
    private String keycloakBaseUrl;

    @Value("${keycloak.realm:oshapp}")
    private String realm;

    @Value("${keycloak.admin.username:admin}")
    private String adminUsername;

    @Value("${keycloak.admin.password:admin}")
    private String adminPassword;

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Email is required"));
            }

            // Get admin token
            String adminToken = getAdminToken();
            
            // Find user by email
            String searchUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users?email=" + email;
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            ResponseEntity<Object[]> searchResponse = restTemplate.exchange(
                searchUrl, HttpMethod.GET, new HttpEntity<>(headers), Object[].class);
            
            if (!searchResponse.getStatusCode().is2xxSuccessful() || searchResponse.getBody() == null || searchResponse.getBody().length == 0) {
                // For security reasons, always return success even if user not found
                return ResponseEntity.ok(Map.of("success", true, "message", "If the email exists, a reset link has been sent"));
            }

            Object[] users = searchResponse.getBody();
            if (users.length == 0) {
                // For security reasons, always return success even if user not found
                return ResponseEntity.ok(Map.of("success", true, "message", "If the email exists, a reset link has been sent"));
            }

            // Get the first user (should be the only one with this email)
            Map<String, Object> user = (Map<String, Object>) users[0];
            String userId = (String) user.get("id");
            String userName = (String) user.get("firstName") + " " + (String) user.get("lastName");
            String userEmail = (String) user.get("email");

            // Send email notification using our EmailService
            boolean emailSent = emailService.sendPasswordResetNotification(userEmail, userName);
            
            if (emailSent) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Password reset email sent successfully"));
            } else {
                return ResponseEntity.ok(Map.of("success", true, "message", "Password reset notification sent. Please check your email."));
            }
                
        } catch (HttpClientErrorException e) {
            log.error("HTTP client error in forgot password: {}", e.getResponseBodyAsString());
            return ResponseEntity.ok(Map.of("success", true, "message", "If the email exists, a reset link has been sent"));
        } catch (HttpServerErrorException e) {
            log.error("HTTP server error in forgot password: {}", e.getResponseBodyAsString());
            return ResponseEntity.ok(Map.of("success", true, "message", "If the email exists, a reset link has been sent"));
        } catch (Exception e) {
            log.error("Error in forgot password", e);
            return ResponseEntity.ok(Map.of("success", true, "message", "If the email exists, a reset link has been sent"));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            String newPassword = (String) request.get("newPassword");
            
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Email is required"));
            }
            
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "New password is required"));
            }

            // Get admin token
            String adminToken = getAdminToken();
            
            // Find user by email
            String searchUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users?email=" + email;
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            ResponseEntity<Object[]> searchResponse = restTemplate.exchange(
                searchUrl, HttpMethod.GET, new HttpEntity<>(headers), Object[].class);
            
            if (!searchResponse.getStatusCode().is2xxSuccessful() || searchResponse.getBody() == null || searchResponse.getBody().length == 0) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "User not found"));
            }

            Object[] users = searchResponse.getBody();
            if (users.length == 0) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "User not found"));
            }

            // Get the first user (should be the only one with this email)
            Map<String, Object> user = (Map<String, Object>) users[0];
            String userId = (String) user.get("id");

            // Update user password
            String updateUrl = keycloakBaseUrl + "/admin/realms/" + realm + "/users/" + userId + "/reset-password";
            Map<String, Object> passwordData = new HashMap<>();
            passwordData.put("type", "password");
            passwordData.put("value", newPassword);
            passwordData.put("temporary", false);
            
            HttpEntity<Map<String, Object>> updateEntity = new HttpEntity<>(passwordData, headers);
            ResponseEntity<Void> updateResponse = restTemplate.exchange(updateUrl, HttpMethod.PUT, updateEntity, Void.class);
            
            if (updateResponse.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Password reset successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to reset password"));
            }
                
        } catch (HttpClientErrorException e) {
            log.error("HTTP client error in reset password: {}", e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("success", false, "message", "Failed to reset password"));
        } catch (HttpServerErrorException e) {
            log.error("HTTP server error in reset password: {}", e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("success", false, "message", "Failed to reset password"));
        } catch (Exception e) {
            log.error("Error in reset password", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Internal server error"));
        }
    }

    private String getAdminToken() {
        try {
            String tokenUrl = keycloakBaseUrl + "/realms/master/protocol/openid-connect/token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            String body = String.format(
                "grant_type=password&client_id=admin-cli&username=%s&password=%s",
                adminUsername, adminPassword
            );
            
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return (String) response.getBody().get("access_token");
            }
        } catch (Exception e) {
            log.error("Error getting admin token", e);
        }
        
        throw new RuntimeException("Failed to get admin token");
    }
} 