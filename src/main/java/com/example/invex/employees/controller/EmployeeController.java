package com.example.invex.employees.controller;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;
import com.example.invex.employees.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
@SecurityRequirement(name = "basicAuth")
@Tag(name = "Employees", description = "Employee management API")
public class EmployeeController {

	private final EmployeeService employeeService;

	@GetMapping
	@Operation(summary = "Get all employees")
	public ResponseEntity<List<EmployeeResponse>> findAll() {
		return ResponseEntity.ok(employeeService.findAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get an employee by ID")
	public ResponseEntity<EmployeeResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(employeeService.findById(id));
	}

	@PostMapping
	@Operation(summary = "Create one or multiple employees")
	public ResponseEntity<List<EmployeeResponse>> create(
			@RequestBody @NotEmpty List<@NotNull @Valid EmployeeCreateRequest> requests) {
		return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(requests));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update an employee")
	public ResponseEntity<EmployeeResponse> update(@PathVariable Long id,
			@Valid @RequestBody EmployeeUpdateRequest request) {
		return ResponseEntity.ok(employeeService.update(id, request));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete an employee")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		employeeService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	@Operation(summary = "Search employees by partial name")
	public ResponseEntity<List<EmployeeResponse>> searchByName(@RequestParam("name") String name) {
		return ResponseEntity.ok(employeeService.searchByName(name));
	}
}