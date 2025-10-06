package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUserId(String userId);
    
    List<Notification> findByUserIdAndReadFalse(String userId);
    
    long countByUserIdAndReadFalse(String userId);
    
    void deleteByUserId(String userId);
} 