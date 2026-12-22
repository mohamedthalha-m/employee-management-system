package com.example.employeeapp;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	List<Employee> findByDepartmentNameContainingIgnoreCase(String name);

	List<Employee> findByNameContainingIgnoreCase(String name);

	boolean existsByDepartmentId(Long departmentId);

	@Query("SELECT e FROM Employee e " + "WHERE (:name = '' OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) "
			+ "AND (:dept = '' OR LOWER(e.department.name) LIKE LOWER(CONCAT('%', :dept, '%')))")
	Page<Employee> search(@Param("name") String name, @Param("dept") String dept, Pageable pageable);
}