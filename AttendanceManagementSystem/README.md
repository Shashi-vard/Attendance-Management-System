# Attendance Management System

## 1. Project Overview

The Attendance Management System is a Java Spring Boot backend application designed to manage employee information, attendance records, leave applications, and holidays.

The application provides REST APIs to perform employee management, attendance tracking, leave management, and holiday management with business validations.

## 2. Technologies Used

- **Programming Language:** Java
- **Backend Framework:** Spring Boot 3.2.2
- **ORM:** Spring Data JPA / Hibernate
- **Database:** MySQL
- **API Testing:** Postman
- **IDE:** Eclipse
- **Build Tool:** Maven

## 3. Project Modules

### Employee Management
- Create, retrieve, update, and delete employee records.
- Maintain employee information such as employee code, name, email, department, designation, role, and joining date.
- Maintain employee active/inactive status.

### Attendance Management
- Employee check-in and check-out.
- HR manual attendance marking.
- Update attendance records.
- Retrieve attendance records.
- Generate monthly attendance reports.
- Calculate attendance percentage based on present days, work-from-home days, and half days.

### Leave Management
- Apply for leave.
- Approve or reject leave applications.
- Cancel leave applications.
- Retrieve employee leave records by date range.
- Retrieve all leave applications.
- Validate overlapping leave applications.
- Calculate total leave days.

### Holiday Management
- Create, retrieve, update, and delete holidays.
- Prevent attendance marking on holidays.
- Validate holiday dates.

## 4. Business Logic and Validations

The application implements the following business validations:

- Prevent duplicate attendance entries for an employee on the same date.
- Prevent attendance marking for inactive employees.
- Prevent attendance marking before the employee joining date.
- Prevent attendance marking for future dates.
- Prevent attendance marking on holidays.
- Validate check-in and check-out operations.
- Prevent overlapping pending or approved leave applications.
- Validate leave start and end dates.
- Prevent leave applications for inactive employees.
- Exclude weekly-off days and holidays from working-day calculations.
- Exclude approved leave days from monthly working-day calculations.
- Support configurable weekly-off days.

## 5. Configurable Weekly Off Days

Weekly-off days are configurable through `application.properties`.

Example:

```properties
attendance.weekly-off-days=SATURDAY,SUNDAY
```

The application uses the configured weekly-off days when calculating monthly working days and approved leave deductions.

## 6. Database Configuration

The application uses MySQL.

Database name:

```text
attendance_management_system
```

Configure the database connection in `application.properties`:

```properties
server.port=8082

spring.datasource.url=jdbc:mysql://${MYSQL_HOST:localhost}:3306/attendance_management_system
spring.datasource.username=root
spring.datasource.password=${MYSQL_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.globally_quoted_identifiers=true
```

Set the `MYSQL_PASSWORD` environment variable before running the application.

## 7. API Testing

All REST APIs can be tested using Postman.

Base URL:

```text
http://localhost:8082
```

Verified API examples:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/attendance/report/{employeeId}/{year}/{month}` | Generate monthly attendance report |
| GET | `/api/leaves/all` | Retrieve all leave applications |
| POST | `/api/leaves/apply` | Apply for leave |
| GET | `/api/leaves/{employeeId}/{startDate}/{endDate}` | Retrieve leaves by date range |
| PUT | `/api/leaves/update-status/{leaveId}/{status}` | Update leave status |
| PUT | `/api/leaves/cancel/{leaveId}` | Cancel leave |

Other employee, attendance, and holiday endpoints are available through their respective controllers.

## 8. Exception Handling

The application uses centralized exception handling through `GlobalExceptionHandler`.

- Handles `ResponseStatusException`.
- Returns appropriate HTTP status codes and error messages.
- Handles unexpected exceptions with a generic internal server error response.

## 9. How to Run the Project

1. Clone the repository from GitHub.
2. Import the project into Eclipse as an existing Maven project.
3. Create the MySQL database named `attendance_management_system`.
4. Configure the database password through the `MYSQL_PASSWORD` environment variable.
5. Verify the application configuration in `application.properties`.
6. Run `AttendanceManagementSystemApplication.java`.
7. Test the REST APIs using Postman.

## 10. Project Status

The backend implementation includes employee management, attendance management, leave management, holiday management, business validations, and monthly attendance reporting.

---

**Project:** Attendance Management System  
**Framework:** Spring Boot  
**Database:** MySQL  
**API Style:** REST APIs