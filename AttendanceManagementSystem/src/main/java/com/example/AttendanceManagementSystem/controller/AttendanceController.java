 package com.example.AttendanceManagementSystem.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AttendanceManagementSystem.dto.MonthlyAttendanceReport;
import com.example.AttendanceManagementSystem.entities.Attendance;
import com.example.AttendanceManagementSystem.service.AttendanceService;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/{employeeId}/{date}")
    public Optional<Attendance> getAttendance(@PathVariable Long employeeId, @PathVariable String date) {
        LocalDate localDate = LocalDate.parse(date);
        return attendanceService.getAttendanceByEmployeeAndDate(employeeId, localDate);
    }
    
    @PostMapping("/check-in")
    public ResponseEntity<Attendance> checkIn(
            @RequestBody Attendance request) {

        Attendance attendance =
                attendanceService.checkIn(request.getEmployeeId());

        return ResponseEntity.ok(attendance);
    }
    
//    only use by HR
    @PostMapping("/check-out")
    public ResponseEntity<Attendance> checkOut(
            @RequestBody Attendance request) {

        Attendance attendance =
                attendanceService.checkOut(request.getEmployeeId());

        return ResponseEntity.ok(attendance);
    }
    
//    only (done)use by HR
    @PostMapping("/mark")
    public ResponseEntity<Attendance> markAttendance(
            @RequestBody Attendance request) {

        Attendance attendance =
                attendanceService.markAttendance(request);

        return ResponseEntity.ok(attendance);
    }

//  only (done)use by HR    
    @PutMapping("/update")
    public ResponseEntity<Attendance> updateAttendance(
            @RequestBody Attendance request) {

        Attendance attendance =
                attendanceService.updateAttendance(request);

        return ResponseEntity.ok(attendance);
    }
    
    @GetMapping("/report/{employeeId}/{year}/{month}")
    public ResponseEntity<MonthlyAttendanceReport> getMonthlyReport(
            @PathVariable Long employeeId,
            @PathVariable int year,
            @PathVariable int month) {

        MonthlyAttendanceReport report =
                attendanceService.getMonthlyReport(employeeId, year, month);

        return ResponseEntity.ok(report);
    }
    
    @GetMapping("/date/{date}")
    public ResponseEntity<List<Attendance>> getAttendanceByDate(
            @PathVariable LocalDate date) {

        List<Attendance> attendanceList =
                attendanceService.getAttendanceByDate(date);

        return ResponseEntity.ok(attendanceList);
    }
    
    @GetMapping("/range/{employeeId}/{startDate}/{endDate}")
    public ResponseEntity<List<Attendance>> getAttendanceByEmployeeAndDateRange(
            @PathVariable Long employeeId,
            @PathVariable LocalDate startDate,
            @PathVariable LocalDate endDate) {

        List<Attendance> attendanceList =
                attendanceService.getAttendanceByEmployeeAndDateRange(
                        employeeId, startDate, endDate);

        return ResponseEntity.ok(attendanceList);
    }
    
    @GetMapping
    public ResponseEntity<List<Attendance>> getAllAttendance() {

        List<Attendance> attendanceList =
                attendanceService.getAllAttendance();

        return ResponseEntity.ok(attendanceList);
    }



}

