package com.example.invex.employees.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.invex.employees.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	@Query("SELECT e FROM Employee e WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%')) ESCAPE '!' "
			+ "OR LOWER(e.middleName) LIKE LOWER(CONCAT('%', :name, '%')) ESCAPE '!'")
	List<Employee> searchByName(@Param("name") String name);

}
