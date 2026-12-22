package com.example.employeeapp;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmployeeService {

	private static final Map<String, String> SORT_FIELDS = Map.of("id", "id", "name", "name", "email", "email",
			"department", "department.name", "designation", "designation", "salary", "salary", "joiningDate",
			"joiningDate");

	private final EmployeeRepository repo;
	private final DepartmentRepository departmentRepo;
	private final LeaveRequestRepository leaveRepo;

	public EmployeeService(EmployeeRepository repo, DepartmentRepository departmentRepo,
			LeaveRequestRepository leaveRepo) {
		this.repo = repo;
		this.departmentRepo = departmentRepo;
		this.leaveRepo = leaveRepo;
	}

	public List<Employee> getAll() {
		return repo.findAll();
	}

	public PageResult<Employee> search(String name, String dept, int page, int size, String sortBy, String dir) {
		String field = SORT_FIELDS.getOrDefault(sortBy, "id");
		Sort sort = "desc".equalsIgnoreCase(dir) ? Sort.by(field).descending() : Sort.by(field).ascending();
		if (!field.equals("id")) {
			sort = sort.and(Sort.by("id"));
		}

		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, sort);

		Page<Employee> result = repo.search(name.trim(), dept.trim(), pageable);
		return new PageResult<>(result.getContent(), result.getNumber(), result.getSize(), result.getTotalElements(),
				result.getTotalPages());
	}

	public Employee getById(Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + id));
	}

	private Department findDepartment(Department d) {
		if (d == null || d.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department is required");
		}
		return departmentRepo.findById(d.getId()).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found: " + d.getId()));
	}

	public Employee add(Employee employee) {
		employee.setDepartment(findDepartment(employee.getDepartment()));
		return repo.save(employee);
	}

	public Employee update(Long id, Employee updated) {
		Employee existing = getById(id);
		existing.setName(updated.getName());
		existing.setEmail(updated.getEmail());
		existing.setDepartment(findDepartment(updated.getDepartment()));
		existing.setDesignation(updated.getDesignation());
		existing.setSalary(updated.getSalary());
		existing.setJoiningDate(updated.getJoiningDate());
		return repo.save(existing);
	}

	@Transactional
	public void delete(Long id) {
		getById(id);
		leaveRepo.deleteByEmployeeId(id);
		repo.deleteById(id);
	}

	public List<Employee> searchByDepartment(String dept) {
		return repo.findByDepartmentNameContainingIgnoreCase(dept);
	}

	public List<Employee> searchByName(String name) {
		return repo.findByNameContainingIgnoreCase(name);
	}
}