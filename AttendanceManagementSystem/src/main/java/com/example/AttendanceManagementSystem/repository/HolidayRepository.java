package com.example.AttendanceManagementSystem.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AttendanceManagementSystem.entities.Holiday;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {
    List<Holiday> findByDate(LocalDate date);
    boolean existsByDate(LocalDate date);
    boolean existsByDateAndIdNot(LocalDate date, Long id);
}

