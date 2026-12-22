package com.example.employeeapp;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

	List<LeaveRequest> findAllByOrderByIdDesc();

	List<LeaveRequest> findByEmployeeIdOrderByIdDesc(Long employeeId);

	void deleteByEmployeeId(Long employeeId);

	@Query("SELECT COUNT(l) FROM LeaveRequest l " + "WHERE l.employee.id = :employeeId " + "AND l.status <> :excluded "
			+ "AND l.startDate <= :endDate " + "AND l.endDate >= :startDate")
	long countOverlapping(@Param("employeeId") Long employeeId, @Param("excluded") LeaveStatus excluded,
			@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}