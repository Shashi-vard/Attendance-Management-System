
package com.example.AttendanceManagementSystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.AttendanceManagementSystem.entities.Employee;
import com.example.AttendanceManagementSystem.repository.EmployeeRepository;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    // Add employee
    public Employee saveEmployee(Employee employee) {

        employee.setId(null);

        if (employeeRepository.existsByEmployeeCode(
                employee.getEmployeeCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Employee code already exists");
        }

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        employee.setActive(true);

        return employeeRepository.save(employee);
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Get active employees
    public List<Employee> getActiveEmployees() {
        return employeeRepository.findByActiveTrue();
    }

    // Get employee by ID
    public Employee getEmployeeById(Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found"));
    }

    // Update employee
    public Employee updateEmployee(Long id, Employee updatedEmployee) {

        Employee existingEmployee = getEmployeeById(id);
        
        if (updatedEmployee.getJoiningDate() != null
                && updatedEmployee.getJoiningDate().isAfter(java.time.LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Joining date cannot be in the future!");
        }

        if (employeeRepository.existsByEmployeeCode(
                updatedEmployee.getEmployeeCode())
                && !existingEmployee.getEmployeeCode().equals(
                        updatedEmployee.getEmployeeCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Employee code already exists");
        }

        if (employeeRepository.existsByEmail(updatedEmployee.getEmail())
                && !existingEmployee.getEmail().equals(
                        updatedEmployee.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        existingEmployee.setEmployeeCode(updatedEmployee.getEmployeeCode());
        existingEmployee.setName(updatedEmployee.getName());
        existingEmployee.setEmail(updatedEmployee.getEmail());
        existingEmployee.setDepartment(updatedEmployee.getDepartment());
        existingEmployee.setDesignation(updatedEmployee.getDesignation());
        existingEmployee.setRole(updatedEmployee.getRole());
        existingEmployee.setJoiningDate(updatedEmployee.getJoiningDate());
        existingEmployee.setActive(updatedEmployee.getActive());

        return employeeRepository.save(existingEmployee);
    }

    // Deactivate employee
    public Employee deactivateEmployee(Long id) {

        Employee employee = getEmployeeById(id);

        employee.setActive(false);

        return employeeRepository.save(employee);
    }
}

