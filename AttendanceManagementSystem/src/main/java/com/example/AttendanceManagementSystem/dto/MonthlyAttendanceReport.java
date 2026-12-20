package com.example.AttendanceManagementSystem.dto;

public class MonthlyAttendanceReport {

    private long employeeId;
    private int month;
    private int year;
    private int totalPresent;
    private int totalAbsent;
    private int totalHalfDay;
	private int totalLeave;    
	private int totalWorkFromHome;
    private int totalWorkingDays;
    private double attendancePercentage;
	public long getEmployeeId() {
		return employeeId;
	}
	public void setEmployeeId(long employeeId) {
		this.employeeId = employeeId;
	}
	public int getMonth() {
		return month;
	}
	public void setMonth(int month) {
		this.month = month;
	}
	public int getYear() {
		return year;
	}
	public void setYear(int year) {
		this.year = year;
	}
	public int getTotalPresent() {
		return totalPresent;
	}
	public void setTotalPresent(int totalPresent) {
		this.totalPresent = totalPresent;
	}
	public int getTotalAbsent() {
		return totalAbsent;
	}
	public void setTotalAbsent(int totalAbsent) {
		this.totalAbsent = totalAbsent;
	}
	public int getTotalHalfDay() {
		return totalHalfDay;
	}
	public void setTotalHalfDay(int totalHalfDay) {
		this.totalHalfDay = totalHalfDay;
	}
	public int getTotalLeave() {
		return totalLeave;
	}
	public void setTotalLeave(int totalLeave) {
		this.totalLeave = totalLeave;
	}
	public int getTotalWorkFromHome() {
		return totalWorkFromHome;
	}
	public void setTotalWorkFromHome(int totalWorkFromHome) {
		this.totalWorkFromHome = totalWorkFromHome;
	}
	public int getTotalWorkingDays() {
		return totalWorkingDays;
	}
	public void setTotalWorkingDays(int totalWorkingDays) {
		this.totalWorkingDays = totalWorkingDays;
	}
	public double getAttendancePercentage() {
		return attendancePercentage;
	}
	public void setAttendancePercentage(double attendancePercentage) {
		this.attendancePercentage = attendancePercentage;
	}
	public MonthlyAttendanceReport(long employeeId, int month, int year, int totalPresent, int totalAbsent,
			int totalHalfDay, int totalLeave, int totalWorkFromHome, int totalWorkingDays,
			double attendancePercentage) {
		super();
		this.employeeId = employeeId;
		this.month = month;
		this.year = year;
		this.totalPresent = totalPresent;
		this.totalAbsent = totalAbsent;
		this.totalHalfDay = totalHalfDay;
		this.totalLeave = totalLeave;
		this.totalWorkFromHome = totalWorkFromHome;
		this.totalWorkingDays = totalWorkingDays;
		this.attendancePercentage = attendancePercentage;
	}
    
//	The important difference: Entity stores individual records; DTO carries the calculated summary.
//	Your AttendanceService calculates the monthly attendance details and creates an object of MonthlyAttendanceReport.
//	The controller returns this object, and Spring Boot converts it into JSON automatically.

}
