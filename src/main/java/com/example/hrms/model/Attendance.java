package com.example.hrms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "attendance")
public class Attendance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	private int userId;

	@Column(length = 100)
	private String employeeName;

	@Column(length = 100)
	private String employeeEmail;

	@Column(length = 50)
	private String department;

	@Column(length = 20)
	private String date; // YYYY-MM-DD

	@Column(length = 20)
	private String checkInTime; // HH:mm:ss

	@Column(length = 20)
	private String checkOutTime; // HH:mm:ss

	@Column(length = 30)
	private String status = "PRESENT"; // "PRESENT", "HALF_DAY", "LATE", "ABSENT"

	@Column(length = 255)
	private String remarks;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getEmployeeName() {
		return employeeName;
	}

	public void setEmployeeName(String employeeName) {
		this.employeeName = employeeName;
	}

	public String getEmployeeEmail() {
		return employeeEmail;
	}

	public void setEmployeeEmail(String employeeEmail) {
		this.employeeEmail = employeeEmail;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getCheckInTime() {
		return checkInTime;
	}

	public void setCheckInTime(String checkInTime) {
		this.checkInTime = checkInTime;
	}

	public String getCheckOutTime() {
		return checkOutTime;
	}

	public void setCheckOutTime(String checkOutTime) {
		this.checkOutTime = checkOutTime;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getDuration() {
		if (checkInTime == null || checkInTime.trim().isEmpty()) {
			return "—";
		}
		try {
			java.time.LocalTime in = java.time.LocalTime.parse(checkInTime);
			java.time.LocalTime out = (checkOutTime != null && !checkOutTime.trim().isEmpty()) 
					? java.time.LocalTime.parse(checkOutTime) 
					: java.time.LocalTime.now();
			long minutes = java.time.temporal.ChronoUnit.MINUTES.between(in, out);
			if (minutes < 0) minutes = 0;
			long hours = minutes / 60;
			long remMin = minutes % 60;
			if (checkOutTime == null || checkOutTime.trim().isEmpty()) {
				return hours + "h " + remMin + "m (Active)";
			}
			return hours + "h " + remMin + "m";
		} catch (Exception e) {
			return "—";
		}
	}
}

