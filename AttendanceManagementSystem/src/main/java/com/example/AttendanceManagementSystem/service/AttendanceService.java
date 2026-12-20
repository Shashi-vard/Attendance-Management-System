package com.example.AttendanceManagementSystem.service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.YearMonth;
import com.example.AttendanceManagementSystem.repository.EmployeeRepository;
import com.example.AttendanceManagementSystem.dto.MonthlyAttendanceReport;
import com.example.AttendanceManagementSystem.repository.LeaveRepository;
import com.example.AttendanceManagementSystem.entities.Employee;
import com.example.AttendanceManagementSystem.entities.Leave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.example.AttendanceManagementSystem.entities.Attendance;
import com.example.AttendanceManagementSystem.repository.AttendanceRepository;
import com.example.AttendanceManagementSystem.repository.HolidayRepository;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private LeaveRepository leaveRepository;
    @Autowired
    private HolidayRepository holidayRepository;
    @Value("${attendance.weekly-off-days}")
    private String weeklyOffDays;

    public Optional<Attendance> getAttendanceByEmployeeAndDate(Long employeeId, LocalDate date) {
        return attendanceRepository.findByEmployeeIdAndDate(employeeId, date);
    }

  
    private Set<DayOfWeek> getWeeklyOffDays() {
        return Arrays.stream(weeklyOffDays.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toSet());
    }

    public Attendance checkIn(Long employeeId) {
    	
    	LocalDate today = LocalDate.now();

    	Employee employee = employeeRepository.findById(employeeId)
    			.orElseThrow(() -> new ResponseStatusException(
    			        HttpStatus.NOT_FOUND, "Employee not found!"));

    	if (!employee.getActive()) {
    	    throw new ResponseStatusException(
    	            HttpStatus.CONFLICT, "Employee is inactive!");
    	}
    	
    	if (employee.getJoiningDate() != null
    	        && today.isBefore(employee.getJoiningDate())) {
    		throw new ResponseStatusException(
    		        HttpStatus.BAD_REQUEST, "Cannot check in before joining date!");
    	}

    	if (holidayRepository.existsByDate(today))
    	    throw new ResponseStatusException(
    	            HttpStatus.BAD_REQUEST, "Today is a holiday!");
    	// Check whether employee has approved leave today
    	List<Leave> approvedLeaves =
    	        leaveRepository.findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
    	                employeeId, "APPROVED", today, today);

    	if (!approvedLeaves.isEmpty()) {
    	    throw new ResponseStatusException(
    	            HttpStatus.CONFLICT,
    	            "You cannot check in because your leave is approved for today!"
    	    );
    	}

        // Check whether attendance already exists
        Optional<Attendance> existingAttendance =
                attendanceRepository.findByEmployeeIdAndDate(employeeId, today);

        if (existingAttendance.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Attendance already marked for today!"
            );
        }

        // Create new attendance record
        Attendance attendance = new Attendance();

        attendance.setEmployeeId(employeeId);
        attendance.setDate(today);
        attendance.setCheckIn(LocalTime.now());
        attendance.setStatus("PRESENT");
        attendance.setMarkedBy("EMPLOYEE");

        return attendanceRepository.save(attendance);
       }

    public Attendance checkOut(Long employeeId) {

        LocalDate today = LocalDate.now();
        Employee employee = employeeRepository.findById(employeeId)
        		.orElseThrow(() -> new ResponseStatusException(
        		        HttpStatus.NOT_FOUND, "Employee not found!"));

        if (!employee.getActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Employee is inactive!");
        }

        Optional<Attendance> attendanceOptional =
                attendanceRepository.findByEmployeeIdAndDate(employeeId, today);

        if (!attendanceOptional.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Please Check-In first!"
            );
        }

        Attendance attendance = attendanceOptional.get();

        if (attendance.getCheckOut() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Already checked out!"
            );
        }

        attendance.setCheckOut(LocalTime.now());

        return attendanceRepository.save(attendance);
    }
    

    public Attendance markAttendance(Attendance request) {
    	
    	Employee employee = employeeRepository.findById(request.getEmployeeId())
    			.orElseThrow(() -> new ResponseStatusException(
    			        HttpStatus.NOT_FOUND, "Employee not found!"));

    	if (!employee.getActive()) {
    	    throw new ResponseStatusException(
    	            HttpStatus.CONFLICT, "Employee is inactive!");
    	}
    	
    	if (request.getDate().isAfter(LocalDate.now())) {
    	    throw new ResponseStatusException(
    	            HttpStatus.BAD_REQUEST,
    	            "Cannot mark attendance for a future date!");
    	}
    	
    	if (employee.getJoiningDate() != null
    	        && request.getDate().isBefore(employee.getJoiningDate())) {
    		throw new ResponseStatusException(
    		        HttpStatus.BAD_REQUEST, "Cannot mark attendance before joining date!");
    	}
    	
    	if (holidayRepository.existsByDate(request.getDate()))
    	    throw new ResponseStatusException(
    	            HttpStatus.BAD_REQUEST, "Selected date is a holiday!");

        // Check whether attendance already exists
        Optional<Attendance> existingAttendance =
                attendanceRepository.findByEmployeeIdAndDate(
                        request.getEmployeeId(),
                        request.getDate()
                );
   
        if (existingAttendance.isPresent()) {
        	throw new ResponseStatusException(
        	        HttpStatus.CONFLICT,
        	        "Attendance already exists for this employee on this date");
           
        }

        // Validate attendance status
        List<String> validStatuses = List.of(
                "PRESENT",
                "ABSENT",
                "HALF_DAY",
                "LEAVE",
                "WORK_FROM_HOME"
        );

        if (!validStatuses.contains(request.getStatus())) {
        	throw new ResponseStatusException(
        	        HttpStatus.BAD_REQUEST, "Invalid attendance status!");
        }

        request.setMarkedBy("HR");

        return attendanceRepository.save(request);
    }
    

    public Attendance updateAttendance(Attendance request) {
    	
    	Employee employee = employeeRepository.findById(request.getEmployeeId())
    	        .orElseThrow(() -> new ResponseStatusException(
    	                HttpStatus.NOT_FOUND, "Employee not found!"));

    	if (!employee.getActive()) {
    	    throw new ResponseStatusException(
    	            HttpStatus.CONFLICT, "Employee is inactive!");
    	}
    	
    	if (request.getDate().isAfter(LocalDate.now())) {
    	    throw new ResponseStatusException(
    	            HttpStatus.BAD_REQUEST,
    	            "Cannot update attendance for a future date!");
    	}
    	
    	if (employee.getJoiningDate() != null
    	        && request.getDate().isBefore(employee.getJoiningDate())) {
    		throw new ResponseStatusException(
    		        HttpStatus.BAD_REQUEST, "Cannot update attendance before joining date!");
    	}
    	
    	if (holidayRepository.existsByDate(request.getDate()))
    	    throw new ResponseStatusException(
    	            HttpStatus.BAD_REQUEST, "Selected date is a holiday!");

        Optional<Attendance> existingAttendance =
                attendanceRepository.findByEmployeeIdAndDate(
                        request.getEmployeeId(),
                        request.getDate()
                );

        if (!existingAttendance.isPresent()) {
        	throw new ResponseStatusException(
        	        HttpStatus.NOT_FOUND, "Attendance record not found!");
        }

        List<String> validStatuses = java.util.Arrays.asList(
                "PRESENT",
                "ABSENT",
                "HALF_DAY",
                "LEAVE",
                "WORK_FROM_HOME"
        );

        if (!validStatuses.contains(request.getStatus())) {
        	throw new ResponseStatusException(
        	        HttpStatus.BAD_REQUEST, "Invalid attendance status!");
        }

        Attendance attendance = existingAttendance.get();

        attendance.setStatus(request.getStatus());
        attendance.setMarkedBy("HR");

        return attendanceRepository.save(attendance);
    }
    

public MonthlyAttendanceReport getMonthlyReport(
        Long employeeId, int year, int month) {

    // Get the first and last date of the month
    YearMonth yearMonth = YearMonth.of(year, month);
    if (yearMonth.isAfter(YearMonth.now())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot generate report for a future month!");
    }
    
    LocalDate monthStartDate = yearMonth.atDay(1);
    LocalDate endDate = yearMonth.equals(YearMonth.now())
            ? LocalDate.now()
            : yearMonth.atEndOfMonth();

    // Get employee details
    Employee employee = employeeRepository.findById(employeeId)
    		.orElseThrow(() -> new ResponseStatusException(
    		        HttpStatus.NOT_FOUND, "Employee not found!"));

    LocalDate startDate = employee.getJoiningDate() == null
            ? monthStartDate
            : (employee.getJoiningDate().isAfter(monthStartDate)
                    ? employee.getJoiningDate()
                    : monthStartDate);

    // Fetch attendance records
    List<Attendance> records =
            attendanceRepository.findByEmployeeIdAndDateBetween(
                    employeeId, startDate, endDate);

    int present = 0;
    int absent = 0;
    int halfDay = 0;
    int leave = 0;
    int workFromHome = 0;

    for (Attendance attendance : records) {

        String status = attendance.getStatus();

        if ("PRESENT".equals(status)) {
            present++;
        } else if ("ABSENT".equals(status)) {
            absent++;
        } else if ("HALF_DAY".equals(status)) {
            halfDay++;
        } else if ("LEAVE".equals(status)) {
            leave++;
        } else if ("WORK_FROM_HOME".equals(status)) {
            workFromHome++;
        }
    }

 // Calculate working days excluding weekends and holidays
    int workingDays = 0;

    for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {

    	if (!getWeeklyOffDays().contains(date.getDayOfWeek())
    	        && !holidayRepository.existsByDate(date)) {
    	    workingDays++;
    	}
    }

    // Get approved leaves overlapping the report period
    List<Leave> approvedLeaves =
            leaveRepository.findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                    employeeId, "APPROVED", endDate, startDate);

    // Exclude approved leave days from working days
    for (Leave approvedLeave : approvedLeaves) {

        LocalDate leaveStart = approvedLeave.getStartDate().isAfter(startDate)
                ? approvedLeave.getStartDate() : startDate;

        LocalDate leaveEnd = approvedLeave.getEndDate().isBefore(endDate)
                ? approvedLeave.getEndDate() : endDate;

        for (LocalDate date = leaveStart; !date.isAfter(leaveEnd); date = date.plusDays(1)) {

            if (date.getDayOfWeek().getValue() != 6
                    && date.getDayOfWeek().getValue() != 7
                    && !holidayRepository.existsByDate(date)) {

                workingDays--;
            }
        }
    }

    // Calculate attendance percentage
    double attendancePercentage = 0.0;

    if (workingDays > 0) {
        attendancePercentage =
                ((present + workFromHome + (halfDay * 0.5)) / workingDays) * 100;
    }

    return new MonthlyAttendanceReport(
            employeeId,
            month,
            year,
            present,
            absent,
            halfDay,
            leave,
            workFromHome,
            workingDays,
            attendancePercentage
    );
}



public List<Attendance> getAttendanceByEmployeeAndDateRange(
        Long employeeId, LocalDate startDate, LocalDate endDate) {

    if (startDate.isAfter(endDate)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Start date cannot be after end date!");
    }

    return attendanceRepository
            .findByEmployeeIdAndDateBetween(employeeId, startDate, endDate);
}
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }
    
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDate(date);
    }
    
    



}

