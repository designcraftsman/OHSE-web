package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.Employee;

import java.util.List;

public interface EmployeeService {
    
    List<Employee> getAllEmployees();
    
    List<Employee> getAllEmployeesWithUserData();
    
    Employee getEmployeeById(Long id);
    
    Employee createEmployee(Employee employee);
    
    Employee updateEmployee(Employee employee);
    
    void deleteEmployee(Long id);
    
    long getTotalEmployees();
} 