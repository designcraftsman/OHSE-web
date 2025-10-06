package com.ohse.OSHapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String level; // INFO, WARNING, ERROR, SUCCESS
    
    @Column(nullable = false)
    private String category; // AUTH, USER, SYSTEM, SECURITY, ADMIN, BUSINESS
    
    @Column(nullable = false, length = 1000)
    private String message;
    
    @Column(name = "user_id")
    private String userId;
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "endpoint")
    private String endpoint;
    
    @Column(name = "http_method")
    private String httpMethod;
    
    @Column(name = "response_status")
    private Integer responseStatus;
    
    @Column(name = "execution_time_ms")
    private Long executionTimeMs;
    
    @Column(name = "details", columnDefinition = "TEXT")
    private String details; // JSON string for additional details
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Column(name = "request_id")
    private String requestId;
    
    // Constructor for simple logging
    public SystemLog(String level, String category, String message) {
        this.level = level;
        this.category = category;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor for user action logging
    public SystemLog(String level, String category, String message, String userId, String username) {
        this.level = level;
        this.category = category;
        this.message = message;
        this.userId = userId;
        this.username = username;
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor for full logging
    public SystemLog(String level, String category, String message, String userId, String username, 
                    String ipAddress, String userAgent, String endpoint, String httpMethod) {
        this.level = level;
        this.category = category;
        this.message = message;
        this.userId = userId;
        this.username = username;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.endpoint = endpoint;
        this.httpMethod = httpMethod;
        this.createdAt = LocalDateTime.now();
    }
} 