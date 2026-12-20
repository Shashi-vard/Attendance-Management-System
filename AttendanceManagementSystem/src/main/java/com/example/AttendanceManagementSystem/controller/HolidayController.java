package com.example.AttendanceManagementSystem.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AttendanceManagementSystem.entities.Holiday;
import com.example.AttendanceManagementSystem.service.HolidayService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/holiday")
public class HolidayController {

    @Autowired
    private HolidayService holidayService;

    @GetMapping("/{date}")
    public List<Holiday> getHolidays(@PathVariable String date) {
        LocalDate localDate = LocalDate.parse(date);
        return holidayService.getHolidaysByDate(localDate);
    }

    @PostMapping
    public Holiday saveHoliday(@Valid @RequestBody Holiday holiday) {
        return holidayService.saveHoliday(holiday);
    }
    @GetMapping
    public List<Holiday> getAllHolidays() {
        return holidayService.getAllHolidays();
    }
    @DeleteMapping("/delete/{id}")
    public void deleteHoliday(@PathVariable Long id) {
        holidayService.deleteHoliday(id);
    }
    
    @PutMapping("/update/{id}")
    public Holiday updateHoliday(
            @PathVariable Long id,
            @Valid @RequestBody Holiday holiday) {

        return holidayService.updateHoliday(id, holiday);
    }
}

