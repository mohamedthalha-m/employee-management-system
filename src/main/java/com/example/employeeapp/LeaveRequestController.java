package com.example.employeeapp;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {

	private final LeaveRequestService service;

	public LeaveRequestController(LeaveRequestService service) {
		this.service = service;
	}

	@GetMapping
	public List<LeaveRequest> getAll(@RequestParam(required = false) Long employeeId) {
		return service.getAll(employeeId);
	}

	@PostMapping
	public LeaveRequest apply(@Valid @RequestBody LeaveRequest request) {
		return service.apply(request);
	}

	@PutMapping("/{id}/approve")
	public LeaveRequest approve(@PathVariable Long id) {
		return service.decide(id, LeaveStatus.APPROVED);
	}

	@PutMapping("/{id}/reject")
	public LeaveRequest reject(@PathVariable Long id) {
		return service.decide(id, LeaveStatus.REJECTED);
	}

	@DeleteMapping("/{id}")
	public void cancel(@PathVariable Long id) {
		service.cancel(id);
	}
}