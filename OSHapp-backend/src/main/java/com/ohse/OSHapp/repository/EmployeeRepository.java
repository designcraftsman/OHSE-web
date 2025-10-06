package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    Optional<Employee> findByUserEmail(String email);
    
    Optional<Employee> findByUserId(Long userId);
    
    @Query("SELECT COUNT(e) FROM Employee e")
    long countAllEmployees();
    
    @Query("SELECT DISTINCT e FROM Employee e " +
           "JOIN FETCH e.user u " +
           "ORDER BY e.firstName, e.lastName")
    List<Employee> findAllWithUserData();
} 