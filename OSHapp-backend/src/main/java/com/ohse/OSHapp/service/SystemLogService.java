package com.ohse.OSHapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ohse.OSHapp.model.SystemLog;
import com.ohse.OSHapp.repository.SystemLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SystemLogService {
    
    private final SystemLogRepository systemLogRepository;
    private final ObjectMapper objectMapper;
    
    // Simple logging methods
    public void logInfo(String category, String message) {
        saveLog("INFO", category, message, null, null, null, null, null, null);
    }
    
    public void logWarning(String category, String message) {
        saveLog("WARNING", category, message, null, null, null, null, null, null);
    }
    
    public void logError(String category, String message) {
        saveLog("ERROR", category, message, null, null, null, null, null, null);
    }
    
    public void logSuccess(String category, String message) {
        saveLog("SUCCESS", category, message, null, null, null, null, null, null);
    }
    
    // User action logging
    public void logUserAction(String level, String category, String message, String userId, String username) {
        saveLog(level, category, message, userId, username, null, null, null, null);
    }
    
    public void logUserLogin(String userId, String username, String ipAddress, String userAgent) {
        saveLog("SUCCESS", "AUTH", "User login successful", userId, username, ipAddress, userAgent, "/auth/login", "POST");
    }
    
    public void logUserLogout(String userId, String username, String ipAddress) {
        saveLog("INFO", "AUTH", "User logout", userId, username, ipAddress, null, "/auth/logout", "POST");
    }
    
    public void logUserRegistration(String userId, String username, String ipAddress) {
        saveLog("SUCCESS", "AUTH", "User registration successful", userId, username, ipAddress, null, "/auth/register", "POST");
    }
    
    public void logFailedLogin(String username, String ipAddress, String reason) {
        saveLog("ERROR", "AUTH", "Failed login attempt: " + reason, null, username, ipAddress, null, "/auth/login", "POST");
    }
    
    // Admin action logging
    public void logAdminAction(String action, String userId, String username, String details) {
        saveLog("INFO", "ADMIN", "Admin action: " + action, userId, username, null, null, "/admin", "POST", details);
    }
    
    public void logUserCreation(String adminUserId, String adminUsername, String newUserId, String newUsername) {
        String details = String.format("Admin %s created user %s", adminUsername, newUsername);
        saveLog("SUCCESS", "ADMIN", "User created", adminUserId, adminUsername, null, null, "/admin/users", "POST", details);
    }
    
    public void logUserUpdate(String adminUserId, String adminUsername, String targetUserId, String targetUsername) {
        String details = String.format("Admin %s updated user %s", adminUsername, targetUsername);
        saveLog("INFO", "ADMIN", "User updated", adminUserId, adminUsername, null, null, "/admin/users", "PUT", details);
    }
    
    public void logUserDeletion(String adminUserId, String adminUsername, String targetUserId, String targetUsername) {
        String details = String.format("Admin %s deleted user %s", adminUsername, targetUsername);
        saveLog("WARNING", "ADMIN", "User deleted", adminUserId, adminUsername, null, null, "/admin/users", "DELETE", details);
    }
    
    public void logRoleAssignment(String adminUserId, String adminUsername, String targetUserId, String targetUsername, String role) {
        String details = String.format("Admin %s assigned role %s to user %s", adminUsername, role, targetUsername);
        saveLog("INFO", "ADMIN", "Role assigned", adminUserId, adminUsername, null, null, "/admin/roles", "POST", details);
    }
    
    // Security logging
    public void logSecurityEvent(String event, String userId, String username, String ipAddress, String details) {
        saveLog("WARNING", "SECURITY", "Security event: " + event, userId, username, ipAddress, null, "/security", "POST", details);
    }
    
    public void logUnauthorizedAccess(String username, String ipAddress, String endpoint) {
        saveLog("ERROR", "SECURITY", "Unauthorized access attempt", null, username, ipAddress, null, endpoint, "GET");
    }
    
    public void logSuspiciousActivity(String userId, String username, String ipAddress, String activity) {
        saveLog("WARNING", "SECURITY", "Suspicious activity detected: " + activity, userId, username, ipAddress, null, "/security", "POST");
    }
    
    // Business logic logging
    public void logAppointmentCreation(String userId, String username, String appointmentId) {
        String details = String.format("Appointment %s created", appointmentId);
        saveLog("SUCCESS", "BUSINESS", "Appointment created", userId, username, null, null, "/appointments", "POST", details);
    }
    
    public void logAppointmentUpdate(String userId, String username, String appointmentId) {
        String details = String.format("Appointment %s updated", appointmentId);
        saveLog("INFO", "BUSINESS", "Appointment updated", userId, username, null, null, "/appointments", "PUT", details);
    }
    
    public void logAppointmentCancellation(String userId, String username, String appointmentId) {
        String details = String.format("Appointment %s cancelled", appointmentId);
        saveLog("WARNING", "BUSINESS", "Appointment cancelled", userId, username, null, null, "/appointments", "DELETE", details);
    }
    
    public void logIncidentReport(String userId, String username, String incidentId) {
        String details = String.format("Incident %s reported", incidentId);
        saveLog("WARNING", "BUSINESS", "Incident reported", userId, username, null, null, "/incidents", "POST", details);
    }
    
    // System logging
    public void logSystemStartup() {
        saveLog("INFO", "SYSTEM", "Application startup", null, "SYSTEM", null, null, "/system", "STARTUP");
    }
    
    public void logSystemShutdown() {
        saveLog("INFO", "SYSTEM", "Application shutdown", null, "SYSTEM", null, null, "/system", "SHUTDOWN");
    }
    
    public void logDatabaseConnection(String status) {
        saveLog("INFO", "SYSTEM", "Database connection: " + status, null, "SYSTEM", null, null, "/database", "CONNECTION");
    }
    
    public void logExternalServiceCall(String service, String status, Long responseTime) {
        String details = String.format("Service: %s, Response time: %dms", service, responseTime);
        saveLog("INFO", "SYSTEM", "External service call: " + status, null, "SYSTEM", null, null, "/external", "CALL", details);
    }
    
    // HTTP request logging
    public void logHttpRequest(HttpServletRequest request, String userId, String username, Integer responseStatus, Long executionTime) {
        String endpoint = request.getRequestURI();
        String method = request.getMethod();
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        String level = responseStatus >= 400 ? "ERROR" : "INFO";
        String category = responseStatus >= 400 ? "SECURITY" : "SYSTEM";
        
        saveLog(level, category, "HTTP Request", userId, username, ipAddress, userAgent, endpoint, method, 
                String.format("Status: %d, Time: %dms", responseStatus, executionTime));
    }
    
    // Query methods
    public List<SystemLog> getRecentLogs(int limit) {
        return systemLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, limit, Sort.by("createdAt").descending())).getContent();
    }
    
    public List<SystemLog> getLogsByLevel(String level, int limit) {
        return systemLogRepository.findByLevelOrderByCreatedAtDesc(level).stream().limit(limit).toList();
    }
    
    public List<SystemLog> getLogsByCategory(String category, int limit) {
        return systemLogRepository.findByCategoryOrderByCreatedAtDesc(category).stream().limit(limit).toList();
    }
    
    public List<SystemLog> getLogsByUser(String userId, int limit) {
        return systemLogRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().limit(limit).toList();
    }
    
    public List<SystemLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return systemLogRepository.findByDateRangeOrderByCreatedAtDesc(startDate, endDate);
    }
    
    public List<SystemLog> getErrorLogs(int limit) {
        return getLogsByLevel("ERROR", limit);
    }
    
    public List<SystemLog> getSecurityLogs(int limit) {
        return getLogsByCategory("SECURITY", limit);
    }
    
    public List<SystemLog> getAuthLogs(int limit) {
        return getLogsByCategory("AUTH", limit);
    }
    
    public List<SystemLog> getAdminLogs(int limit) {
        return getLogsByCategory("ADMIN", limit);
    }
    
    public Page<SystemLog> getLogsWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return systemLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    public Page<SystemLog> getLogsByLevelWithPagination(String level, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return systemLogRepository.findByLevelOrderByCreatedAtDesc(level, pageable);
    }
    
    public Page<SystemLog> getLogsByCategoryWithPagination(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return systemLogRepository.findByCategoryOrderByCreatedAtDesc(category, pageable);
    }
    
    // Statistics methods
    public Map<String, Object> getLogStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime last24h = now.minusHours(24);
        LocalDateTime last7d = now.minusDays(7);
        LocalDateTime last30d = now.minusDays(30);
        
        // Total counts
        stats.put("totalLogs", systemLogRepository.count());
        stats.put("totalErrors", systemLogRepository.countByLevel("ERROR"));
        stats.put("totalWarnings", systemLogRepository.countByLevel("WARNING"));
        stats.put("totalSecurityEvents", systemLogRepository.countByCategory("SECURITY"));
        
        // Last 24 hours
        stats.put("errorsLast24h", systemLogRepository.countByLevelAndDateRange("ERROR", last24h, now));
        stats.put("warningsLast24h", systemLogRepository.countByLevelAndDateRange("WARNING", last24h, now));
        stats.put("securityEventsLast24h", systemLogRepository.countByCategoryAndDateRange("SECURITY", last24h, now));
        
        // Last 7 days
        stats.put("errorsLast7d", systemLogRepository.countByLevelAndDateRange("ERROR", last7d, now));
        stats.put("warningsLast7d", systemLogRepository.countByLevelAndDateRange("WARNING", last7d, now));
        stats.put("securityEventsLast7d", systemLogRepository.countByCategoryAndDateRange("SECURITY", last7d, now));
        
        // Last 30 days
        stats.put("errorsLast30d", systemLogRepository.countByLevelAndDateRange("ERROR", last30d, now));
        stats.put("warningsLast30d", systemLogRepository.countByLevelAndDateRange("WARNING", last30d, now));
        stats.put("securityEventsLast30d", systemLogRepository.countByCategoryAndDateRange("SECURITY", last30d, now));
        
        return stats;
    }
    
    // Private helper methods
    private void saveLog(String level, String category, String message, String userId, String username, 
                        String ipAddress, String userAgent, String endpoint, String httpMethod) {
        saveLog(level, category, message, userId, username, ipAddress, userAgent, endpoint, httpMethod, null);
    }
    
    private void saveLog(String level, String category, String message, String userId, String username, 
                        String ipAddress, String userAgent, String endpoint, String httpMethod, String details) {
        try {
            SystemLog systemLog = new SystemLog();
            systemLog.setLevel(level);
            systemLog.setCategory(category);
            systemLog.setMessage(message);
            systemLog.setUserId(userId);
            systemLog.setUsername(username);
            systemLog.setIpAddress(ipAddress);
            systemLog.setUserAgent(userAgent);
            systemLog.setEndpoint(endpoint);
            systemLog.setHttpMethod(httpMethod);
            systemLog.setDetails(details);
            systemLog.setCreatedAt(LocalDateTime.now());
            systemLog.setRequestId(UUID.randomUUID().toString());
            
            systemLogRepository.save(systemLog);
            
            // Also log to console for development
            log.info("[{}] [{}] {} - {}", level, category, message, username != null ? username : "SYSTEM");
            
        } catch (Exception e) {
            log.error("Failed to save system log: {}", e.getMessage(), e);
        }
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
} 