package com.example.employeeapp;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class LeaveRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "Employee is required")
	@ManyToOne
	@JoinColumn(name = "employee_id")
	private Employee employee;

	@NotNull(message = "Leave type is required")
	@Enumerated(EnumType.STRING)
	private LeaveType leaveType;

	@NotNull(message = "Start date is required")
	private LocalDate startDate;

	@NotNull(message = "End date is required")
	private LocalDate endDate;

	@NotBlank(message = "Reason is required")
	private String reason;

	@Enumerated(EnumType.STRING)
	private LeaveStatus status;

	private LocalDate appliedOn;

	public long getDays() {
		if (startDate == null || endDate == null)
			return 0;
		return ChronoUnit.DAYS.between(startDate, endDate) + 1;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public LeaveType getLeaveType() {
		return leaveType;
	}

	public void setLeaveType(LeaveType leaveType) {
		this.leaveType = leaveType;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public LeaveStatus getStatus() {
		return status;
	}

	public void setStatus(LeaveStatus status) {
		this.status = status;
	}

	public LocalDate getAppliedOn() {
		return appliedOn;
	}

	public void setAppliedOn(LocalDate appliedOn) {
		this.appliedOn = appliedOn;
	}
}