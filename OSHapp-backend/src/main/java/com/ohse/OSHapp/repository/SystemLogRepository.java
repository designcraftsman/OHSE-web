package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.SystemLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
    
    // Find logs by level
    List<SystemLog> findByLevelOrderByCreatedAtDesc(String level);
    
    // Find logs by category
    List<SystemLog> findByCategoryOrderByCreatedAtDesc(String category);
    
    // Find logs by user
    List<SystemLog> findByUserIdOrderByCreatedAtDesc(String userId);
    
    // Find logs by username
    List<SystemLog> findByUsernameOrderByCreatedAtDesc(String username);
    
    // Find logs by level and category
    List<SystemLog> findByLevelAndCategoryOrderByCreatedAtDesc(String level, String category);
    
    // Find logs by date range
    @Query("SELECT l FROM SystemLog l WHERE l.createdAt BETWEEN :startDate AND :endDate ORDER BY l.createdAt DESC")
    List<SystemLog> findByDateRangeOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate, 
                                                       @Param("endDate") LocalDateTime endDate);
    
    // Find logs by date range and level
    @Query("SELECT l FROM SystemLog l WHERE l.createdAt BETWEEN :startDate AND :endDate AND l.level = :level ORDER BY l.createdAt DESC")
    List<SystemLog> findByDateRangeAndLevelOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate, 
                                                               @Param("endDate") LocalDateTime endDate,
                                                               @Param("level") String level);
    
    // Find logs by date range and category
    @Query("SELECT l FROM SystemLog l WHERE l.createdAt BETWEEN :startDate AND :endDate AND l.category = :category ORDER BY l.createdAt DESC")
    List<SystemLog> findByDateRangeAndCategoryOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate, 
                                                                  @Param("endDate") LocalDateTime endDate,
                                                                  @Param("category") String category);
    
    // Find logs by user and date range
    @Query("SELECT l FROM SystemLog l WHERE l.userId = :userId AND l.createdAt BETWEEN :startDate AND :endDate ORDER BY l.createdAt DESC")
    List<SystemLog> findByUserIdAndDateRangeOrderByCreatedAtDesc(@Param("userId") String userId,
                                                                @Param("startDate") LocalDateTime startDate, 
                                                                @Param("endDate") LocalDateTime endDate);
    
    // Find logs containing message text
    @Query("SELECT l FROM SystemLog l WHERE l.message LIKE %:searchTerm% ORDER BY l.createdAt DESC")
    List<SystemLog> findByMessageContainingOrderByCreatedAtDesc(@Param("searchTerm") String searchTerm);
    
    // Find logs by endpoint
    List<SystemLog> findByEndpointOrderByCreatedAtDesc(String endpoint);
    
    // Find logs by HTTP method
    List<SystemLog> findByHttpMethodOrderByCreatedAtDesc(String httpMethod);
    
    // Find logs with pagination
    Page<SystemLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    // Find logs by level with pagination
    Page<SystemLog> findByLevelOrderByCreatedAtDesc(String level, Pageable pageable);
    
    // Find logs by category with pagination
    Page<SystemLog> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    
    // Count logs by level
    long countByLevel(String level);
    
    // Count logs by category
    long countByCategory(String category);
    
    // Count logs by level and date range
    @Query("SELECT COUNT(l) FROM SystemLog l WHERE l.level = :level AND l.createdAt BETWEEN :startDate AND :endDate")
    long countByLevelAndDateRange(@Param("level") String level, 
                                 @Param("startDate") LocalDateTime startDate, 
                                 @Param("endDate") LocalDateTime endDate);
    
    // Count logs by category and date range
    @Query("SELECT COUNT(l) FROM SystemLog l WHERE l.category = :category AND l.createdAt BETWEEN :startDate AND :endDate")
    long countByCategoryAndDateRange(@Param("category") String category, 
                                    @Param("startDate") LocalDateTime startDate, 
                                    @Param("endDate") LocalDateTime endDate);
    
    // Find recent logs (last 24 hours)
    @Query("SELECT l FROM SystemLog l WHERE l.createdAt >= :startDate ORDER BY l.createdAt DESC")
    List<SystemLog> findRecentLogsOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate);
    
    // Find error logs from last 24 hours
    @Query("SELECT l FROM SystemLog l WHERE l.level = 'ERROR' AND l.createdAt >= :startDate ORDER BY l.createdAt DESC")
    List<SystemLog> findRecentErrorLogsOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate);
    
    // Find security events from last 24 hours
    @Query("SELECT l FROM SystemLog l WHERE l.category = 'SECURITY' AND l.createdAt >= :startDate ORDER BY l.createdAt DESC")
    List<SystemLog> findRecentSecurityLogsOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate);
} 