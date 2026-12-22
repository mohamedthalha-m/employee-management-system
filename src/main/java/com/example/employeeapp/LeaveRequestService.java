package com.example.employeeapp;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LeaveRequestService {

	private final LeaveRequestRepository repo;
	private final EmployeeRepository employeeRepo;

	public LeaveRequestService(LeaveRequestRepository repo, EmployeeRepository employeeRepo) {
		this.repo = repo;
		this.employeeRepo = employeeRepo;
	}

	public List<LeaveRequest> getAll(Long employeeId) {
		if (employeeId == null) {
			return repo.findAllByOrderByIdDesc();
		}
		return repo.findByEmployeeIdOrderByIdDesc(employeeId);
	}

	private LeaveRequest getById(Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found: " + id));
	}

	public LeaveRequest apply(LeaveRequest request) {
		if (request.getEmployee() == null || request.getEmployee().getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee is required");
		}
		Employee employee = employeeRepo.findById(request.getEmployee().getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Employee not found: " + request.getEmployee().getId()));

		if (request.getEndDate().isBefore(request.getStartDate())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date cannot be before start date");
		}

		long overlaps = repo.countOverlapping(employee.getId(), LeaveStatus.REJECTED, request.getStartDate(),
				request.getEndDate());
		if (overlaps > 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"This employee already has a leave request on these dates");
		}

		request.setId(null);
		request.setEmployee(employee);
		request.setStatus(LeaveStatus.PENDING);
		request.setAppliedOn(LocalDate.now());
		return repo.save(request);
	}

	public LeaveRequest decide(Long id, LeaveStatus newStatus) {
		LeaveRequest request = getById(id);
		if (request.getStatus() != LeaveStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending requests can be approved or rejected");
		}
		request.setStatus(newStatus);
		return repo.save(request);
	}

	public void cancel(Long id) {
		LeaveRequest request = getById(id);
		if (request.getStatus() != LeaveStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending requests can be cancelled");
		}
		repo.deleteById(id);
	}
}