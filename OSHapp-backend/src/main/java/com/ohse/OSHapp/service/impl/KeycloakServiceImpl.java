package com.ohse.OSHapp.service.impl;

import com.ohse.OSHapp.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakServiceImpl implements KeycloakService {

    @Value("${keycloak.auth-server-url}")
    private String keycloakUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.resource}")
    private String clientId;

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Map<String, Object> createUserInKeycloak(String email, String password, List<String> roles) {
        try {
            String accessToken = getAdminAccessToken();
            
            Map<String, Object> userRepresentation = new HashMap<>();
            userRepresentation.put("username", email.split("@")[0]);
            userRepresentation.put("email", email);
            userRepresentation.put("enabled", true);
            userRepresentation.put("emailVerified", true);
            
            Map<String, Object> credentials = new HashMap<>();
            credentials.put("type", "password");
            credentials.put("value", password);
            credentials.put("temporary", false);
            userRepresentation.put("credentials", List.of(credentials));
            
            // Add roles
            if (roles != null && !roles.isEmpty()) {
                userRepresentation.put("realmRoles", roles);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(userRepresentation, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                keycloakUrl + "/admin/realms/" + realm + "/users",
                request,
                Map.class
            );

            Map<String, Object> result = new HashMap<>();
            result.put("success", response.getStatusCode().is2xxSuccessful());
            result.put("message", "User created in Keycloak");
            return result;

        } catch (Exception e) {
            log.error("Error creating user in Keycloak", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> updateUserInKeycloak(String keycloakId, String email, List<String> roles, Boolean enabled) {
        try {
            String accessToken = getAdminAccessToken();
            
            Map<String, Object> userRepresentation = new HashMap<>();
            if (email != null) {
                userRepresentation.put("email", email);
                userRepresentation.put("username", email.split("@")[0]);
            }
            if (enabled != null) {
                userRepresentation.put("enabled", enabled);
            }
            if (roles != null && !roles.isEmpty()) {
                userRepresentation.put("realmRoles", roles);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(userRepresentation, headers);
            
            restTemplate.put(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + keycloakId,
                request
            );

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "User updated in Keycloak");
            return result;

        } catch (Exception e) {
            log.error("Error updating user in Keycloak", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public void deleteUserFromKeycloak(String keycloakId) {
        try {
            String accessToken = getAdminAccessToken();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + keycloakId,
                HttpMethod.DELETE,
                request,
                Void.class
            );
        } catch (Exception e) {
            log.error("Error deleting user from Keycloak", e);
            throw new RuntimeException("Failed to delete user from Keycloak", e);
        }
    }

    @Override
    public Map<String, Object> syncUsersFromKeycloak() {
        try {
            String accessToken = getAdminAccessToken();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            ResponseEntity<List> response = restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/users",
                HttpMethod.GET,
                request,
                List.class
            );

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("syncedUsers", response.getBody().size());
            result.put("message", "Users synced from Keycloak");
            return result;

        } catch (Exception e) {
            log.error("Error syncing users from Keycloak", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public List<Map<String, Object>> getKeycloakRoles() {
        try {
            String accessToken = getAdminAccessToken();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            ResponseEntity<List> response = restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/roles",
                HttpMethod.GET,
                request,
                List.class
            );

            return response.getBody();

        } catch (Exception e) {
            log.error("Error getting Keycloak roles", e);
            return List.of();
        }
    }

    @Override
    public Map<String, Object> createRoleInKeycloak(String roleName) {
        try {
            String accessToken = getAdminAccessToken();
            
            Map<String, Object> roleRepresentation = new HashMap<>();
            roleRepresentation.put("name", roleName);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(roleRepresentation, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                keycloakUrl + "/admin/realms/" + realm + "/roles",
                request,
                Map.class
            );

            Map<String, Object> result = new HashMap<>();
            result.put("success", response.getStatusCode().is2xxSuccessful());
            result.put("roleName", roleName);
            return result;

        } catch (Exception e) {
            log.error("Error creating role in Keycloak", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public void deleteRoleFromKeycloak(String roleName) {
        try {
            String accessToken = getAdminAccessToken();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/roles/" + roleName,
                HttpMethod.DELETE,
                request,
                Void.class
            );
        } catch (Exception e) {
            log.error("Error deleting role from Keycloak", e);
            throw new RuntimeException("Failed to delete role from Keycloak", e);
        }
    }

    @Override
    public Map<String, Object> getUserFromKeycloak(String keycloakId) {
        try {
            String accessToken = getAdminAccessToken();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + keycloakId,
                HttpMethod.GET,
                request,
                Map.class
            );

            return response.getBody();

        } catch (Exception e) {
            log.error("Error getting user from Keycloak", e);
            return new HashMap<>();
        }
    }

    @Override
    public List<Map<String, Object>> getAllUsersFromKeycloak() {
        try {
            String accessToken = getAdminAccessToken();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            ResponseEntity<List> response = restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/users",
                HttpMethod.GET,
                request,
                List.class
            );

            return response.getBody();

        } catch (Exception e) {
            log.error("Error getting users from Keycloak", e);
            return List.of();
        }
    }

    private String getAdminAccessToken() {
        try {
            MultiValueMap<String, String> tokenRequest = new LinkedMultiValueMap<>();
            tokenRequest.add("client_id", "admin-cli");
            tokenRequest.add("username", adminUsername);
            tokenRequest.add("password", adminPassword);
            tokenRequest.add("grant_type", "password");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(tokenRequest, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    "http://localhost:8080/realms/master/protocol/openid-connect/token",
                    request,
                    Map.class
            );

            return (String) response.getBody().get("access_token");

        } catch (Exception e) {
            log.error("Error getting admin access token", e);
            throw new RuntimeException("Failed to get admin access token", e);
        }
    }

} 