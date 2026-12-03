package com.example.invex.employees.controller;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import com.example.invex.employees.response.ErrorResponse;
import com.example.invex.employees.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/employees", produces = MediaType.APPLICATION_JSON_VALUE)
@SecurityRequirement(name = "basicAuth")
@Tag(name = "Employees", description = "Employee management API")
public class EmployeeController {

	private final EmployeeService employeeService;

	@GetMapping
	@Operation(summary = "Get all employees", description = "Returns all registered employees.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Employees retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class)))),
			@ApiResponse(responseCode = "401", description = "Authentication required or invalid credentials", content = @Content) })
	public ResponseEntity<List<EmployeeResponse>> findAll() {
		return ResponseEntity.ok(employeeService.findAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get an employee by ID", description = "Returns the employee associated with the specified ID.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Employee retrieved successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EmployeeResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid employee ID", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "401", description = "Authentication required or invalid credentials", content = @Content),
			@ApiResponse(responseCode = "404", description = "Employee not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public ResponseEntity<EmployeeResponse> findById(
			@Parameter(description = "Employee ID", example = "1", required = true) @PathVariable Long id) {
		return ResponseEntity.ok(employeeService.findById(id));
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Create one or multiple employees", description = "Accepts a single employee object or a non-empty array of employees.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Employees created successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class)))),
			@ApiResponse(responseCode = "400", description = "Invalid employee data or request format", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "401", description = "Authentication required or invalid credentials", content = @Content) })
	public ResponseEntity<List<EmployeeResponse>> create(
			@RequestBody @NotEmpty List<@NotNull @Valid EmployeeCreateRequest> requests) {
		return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(requests));
	}

	@PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update an employee", description = "Updates all or selected employee fields. Omitted fields remain unchanged.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Employee updated successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EmployeeResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid employee ID or request data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "401", description = "Authentication required or invalid credentials", content = @Content),
			@ApiResponse(responseCode = "404", description = "Employee not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public ResponseEntity<EmployeeResponse> update(
			@Parameter(description = "Employee ID", example = "1", required = true) @PathVariable Long id,
			@Valid @RequestBody EmployeeUpdateRequest request) {
		return ResponseEntity.ok(employeeService.update(id, request));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete an employee", description = "Deletes the employee associated with the specified ID.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "204", description = "Employee deleted successfully", content = @Content),
			@ApiResponse(responseCode = "400", description = "Invalid employee ID", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "401", description = "Authentication required or invalid credentials", content = @Content),
			@ApiResponse(responseCode = "404", description = "Employee not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public ResponseEntity<Void> delete(
			@Parameter(description = "Employee ID", example = "1", required = true) @PathVariable Long id) {
		employeeService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	@Operation(summary = "Search employees by partial name", description = "Performs a case-insensitive search by first or middle name. Returns an empty array when no matches are found.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Search completed successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class)))),
			@ApiResponse(responseCode = "400", description = "Missing or empty search parameter", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "401", description = "Authentication required or invalid credentials", content = @Content) })
	public ResponseEntity<List<EmployeeResponse>> searchByName(
			@Parameter(description = "Partial employee name", example = "Joseph", required = true) @RequestParam("name") String name) {
		return ResponseEntity.ok(employeeService.searchByName(name));
	}
}