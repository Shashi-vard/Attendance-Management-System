package com.example.AttendanceManagementSystem.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.AttendanceManagementSystem.entities.Leave;
import com.example.AttendanceManagementSystem.repository.LeaveRepository;
import com.example.AttendanceManagementSystem.entities.Employee;
import com.example.AttendanceManagementSystem.repository.EmployeeRepository;

@Service
public class LeaveService {

    @Autowired
    private LeaveRepository leaveRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Leave> getLeavesByEmployeeAndDateRange(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return leaveRepository.findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                employeeId, endDate, startDate);
    }

//    public void saveLeave(Leave leave) {
//        leaveRepository.save(leave);
//    }
    
    public Leave applyForLeave(Leave request) {

        // Validate leave dates
        if (request.getStartDate() == null ||
            request.getEndDate() == null ||
            request.getEmployeeId() == null) {

        	throw new ResponseStatusException(
        	        HttpStatus.BAD_REQUEST, "Required fields cannot be empty!");
        }
        
     // Validate employee existence and active status
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found!"));

        if (!employee.getActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Inactive employees cannot apply for leave!");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
        	throw new ResponseStatusException(
        	        HttpStatus.BAD_REQUEST, "Invalid leave dates!");
        }

        // Check overlapping leave applications
        List<Leave> existingLeaves =
                leaveRepository
                .findByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                    request.getEmployeeId(),
                    List.of("PENDING", "APPROVED"),
                    request.getEndDate(),
                    request.getStartDate()
                );

        if (!existingLeaves.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Leave already exists for this period!");
        }

        // Set initial leave status
        request.setStatus("PENDING");

        return leaveRepository.save(request);
    }
    
//    only done by HR
    public Leave updateLeaveStatus(Long leaveId, String status) {

        Leave leave = leaveRepository.findById(leaveId)
        		.orElseThrow(() -> new ResponseStatusException(
        		        HttpStatus.NOT_FOUND, "Leave not found!"));

        if (!leave.getStatus().equals("PENDING"))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Leave already processed!");

        if (status == null ||
                (!status.equals("APPROVED") && !status.equals("REJECTED"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid status!");
        }

        leave.setStatus(status);
        return leaveRepository.save(leave);
    }
    
//  only done by HR    
    public Leave cancelLeave(Long leaveId) {

        Leave leave = leaveRepository.findById(leaveId)
        		.orElseThrow(() -> new ResponseStatusException(
        		        HttpStatus.NOT_FOUND, "Leave not found!"));

        if (!leave.getStatus().equals("PENDING")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only pending leaves can be cancelled!");
        }

        leave.setStatus("CANCELLED");
        return leaveRepository.save(leave);
    }

}

