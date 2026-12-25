package com.example.AttendanceManagementSystem.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AttendanceManagementSystem.entities.Leave;
import com.example.AttendanceManagementSystem.service.LeaveService;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;
    
    @GetMapping("/all")
    public List<Leave> getAllLeaves() {
        return leaveService.getAllLeaves();
    }

    @GetMapping("/{employeeId}/{startDate}/{endDate}")
    public List<Leave> getLeaves(@PathVariable Long employeeId,
                                 @PathVariable String startDate,
                                 @PathVariable String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        return leaveService.getLeavesByEmployeeAndDateRange(employeeId, start, end);
    }
    
    

    @PostMapping("/apply")
    public Leave applyForLeave(@RequestBody Leave leave) {
        return leaveService.applyForLeave(leave);
    }
    @PutMapping("/update-status/{leaveId}/{status}")
    public Leave updateLeaveStatus(@PathVariable Long leaveId,
                                   @PathVariable String status) {
    	return leaveService.updateLeaveStatus(leaveId, status.toUpperCase(Locale.ROOT));
    }
    @PutMapping("/cancel/{leaveId}")
    public Leave cancelLeave(@PathVariable Long leaveId) {
        return leaveService.cancelLeave(leaveId);
    }
}


