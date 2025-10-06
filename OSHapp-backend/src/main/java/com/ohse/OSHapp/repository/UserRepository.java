package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.active = true")
    long countActiveUsers();
    
    @Query("SELECT COUNT(u) FROM User u")
    long countAllUsers();
    
    Optional<User> findByDossierNumber(String dossierNumber);
    
    Optional<User> findByMatriculeNumber(String matriculeNumber);
    
    Optional<User> findByKeycloakId(String keycloakId);
    
    @Query("SELECT u FROM User u WHERE u.gender IS NULL OR u.gender = ''")
    List<User> findByGenderIsNull();
} 