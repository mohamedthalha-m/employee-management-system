package com.example.employeeapp;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

	private final EmployeeService service;

	public EmployeeController(EmployeeService service) {
		this.service = service;
	}

	@GetMapping
	public List<Employee> getAll() {
		return service.getAll();
	}

	@GetMapping("/{id}")
	public Employee getOne(@PathVariable Long id) {
		return service.getById(id);
	}

	@GetMapping("/search")
	public List<Employee> search(@RequestParam String dept) {
		return service.searchByDepartment(dept);
	}

	@GetMapping("/page")
	public PageResult<Employee> page(@RequestParam(defaultValue = "") String name,
			@RequestParam(defaultValue = "") String dept, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String dir) {
		return service.search(name, dept, page, size, sortBy, dir);
	}

	@GetMapping("/search/name")
	public List<Employee> searchByName(@RequestParam String name) {
		return service.searchByName(name);
	}

	@PostMapping
	public Employee add(@Valid @RequestBody Employee employee) {
		return service.add(employee);
	}

	@PutMapping("/{id}")
	public Employee update(@PathVariable Long id, @Valid @RequestBody Employee employee) {
		return service.update(id, employee);
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}
}