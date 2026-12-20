
package com.example.AttendanceManagementSystem.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.AttendanceManagementSystem.entities.Employee;
import com.example.AttendanceManagementSystem.service.EmployeeService;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // Add employee
    @PostMapping
    public ResponseEntity<Employee> saveEmployee(
            @Valid @RequestBody Employee employee) {

        return new ResponseEntity<>(
                employeeService.saveEmployee(employee),
                HttpStatus.CREATED);
    }

    // Get all employees
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    // Get active employees
    @GetMapping("/active")
    public List<Employee> getActiveEmployees() {
        return employeeService.getActiveEmployees();
    }

    // Get employee by ID
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id);
    }

    // Update employee
    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody Employee employee) {

        return employeeService.updateEmployee(id, employee);
    }

    // Deactivate employee
    @PutMapping("/{id}/deactivate")
    public Employee deactivateEmployee(@PathVariable Long id) {
        return employeeService.deactivateEmployee(id);
    }
  
}

