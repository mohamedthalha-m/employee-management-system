package com.example.employeeapp;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DepartmentService {

	private final DepartmentRepository repo;
	private final EmployeeRepository employeeRepo;

	public DepartmentService(DepartmentRepository repo, EmployeeRepository employeeRepo) {
		this.repo = repo;
		this.employeeRepo = employeeRepo;
	}

	public List<Department> getAll() {
		return repo.findAll();
	}

	public Department add(Department department) {
		if (repo.existsByNameIgnoreCase(department.getName().trim())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Department already exists");
		}
		department.setName(department.getName().trim());
		return repo.save(department);
	}

	public void delete(Long id) {
		if (!repo.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found: " + id);
		}
		if (employeeRepo.existsByDepartmentId(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Cannot delete: this department still has employees");
		}
		repo.deleteById(id);
	}
}