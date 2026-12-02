package com.example.invex.employees.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.invex.employees.entity.Employee;
import com.example.invex.employees.exception.EmployeeNotFoundException;
import com.example.invex.employees.exception.InvalidEmployeeException;
import com.example.invex.employees.mapper.EmployeeMapper;
import com.example.invex.employees.repository.EmployeeRepository;
import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;
import com.example.invex.employees.service.EmployeeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

	private final EmployeeRepository employeeRepository;
	private final EmployeeMapper employeeMapper;

	@Override
	public List<EmployeeResponse> findAll() {
		return employeeRepository.findAll().stream().map(employeeMapper::toResponse).toList();
	}

	@Override
	public EmployeeResponse findById(Long id) {
		return employeeMapper.toResponse(findEmployeeById(id));
	}

	@Override
	@Transactional
	public List<EmployeeResponse> create(List<EmployeeCreateRequest> requests) {

		if (requests == null || requests.isEmpty()) {
			throw new InvalidEmployeeException("At least one employee is required");
		}

		if (requests.stream().anyMatch(Objects::isNull)) {
			throw new InvalidEmployeeException("Employee data must not be null");
		}

		List<Employee> employees = requests.stream().map(employeeMapper::toEntity).toList();
		employees.forEach(this::validateEmployee);

		List<Employee> savedEmployees = employeeRepository.saveAll(employees);
		log.info("Created {} employees", savedEmployees.size());

		return savedEmployees.stream().map(employeeMapper::toResponse).toList();
	}

	@Override
	@Transactional
	public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {

		if (request == null) {
			throw new InvalidEmployeeException("Employee data is required");
		}

		Employee employee = findEmployeeById(id);
		employeeMapper.updateEntity(request, employee);

		validateEmployee(employee);

		Employee updatedEmployee = employeeRepository.save(employee);
		log.info("Updated employee with ID: {}", id);

		return employeeMapper.toResponse(updatedEmployee);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Employee employee = findEmployeeById(id);
		employeeRepository.delete(employee);
		log.info("Deleted employee with ID: {}", id);
	}

	@Override
	public List<EmployeeResponse> searchByName(String name) {
		if (name == null || name.isBlank()) {
			throw new InvalidEmployeeException("Employee name must not be empty");
		}

		return employeeRepository.searchByName(sanitizeSearchName(name)).stream().map(employeeMapper::toResponse)
				.toList();
	}

	private Employee findEmployeeById(Long id) {

		if (id == null || id <= 0) {
			throw new InvalidEmployeeException("Employee ID must be greater than zero");
		}
		return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
	}

	private void validateEmployee(Employee employee) {

		if (employee.getBirthDate() == null || employee.getAge() == null) {
			throw new InvalidEmployeeException("Birth date and age are required");
		}

		LocalDate currentDate = LocalDate.now();

		if (!employee.getBirthDate().isBefore(currentDate)) {
			throw new InvalidEmployeeException("Birth date must be in the past");
		}
	}

	private String sanitizeSearchName(String name) {
		return name.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_");
	}
}