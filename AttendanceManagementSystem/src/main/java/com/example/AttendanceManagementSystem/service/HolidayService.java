package com.example.AttendanceManagementSystem.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.AttendanceManagementSystem.entities.Holiday;
import com.example.AttendanceManagementSystem.repository.HolidayRepository;

@Service
public class HolidayService {

    @Autowired
    private HolidayRepository holidayRepository;

    public List<Holiday> getHolidaysByDate(LocalDate date) {
        return holidayRepository.findByDate(date);
    }

    public Holiday saveHoliday(Holiday holiday) {

    	if (holidayRepository.existsByDate(holiday.getDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Holiday already exists!");
        }

        return holidayRepository.save(holiday);
    }
    public List<Holiday> getAllHolidays() {
        return holidayRepository.findAll();
    }
    public void deleteHoliday(Long id) {

        if (!holidayRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Holiday not found!");
        }

        holidayRepository.deleteById(id);
    }
    
    public Holiday updateHoliday(Long id, Holiday updatedHoliday) {

        Holiday holiday = holidayRepository.findById(id)
        		.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Holiday not found!"));

        if (holidayRepository.existsByDateAndIdNot(
                updatedHoliday.getDate(), id)) {
        	throw new ResponseStatusException(HttpStatus.CONFLICT, "Holiday already exists!");
        }

        holiday.setDate(updatedHoliday.getDate());
        holiday.setName(updatedHoliday.getName());

        return holidayRepository.save(holiday);
    }
}

