package com.example.invex.employees.service;

import java.util.List;

import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;

public interface EmployeeService {

	List<EmployeeResponse> findAll();

	EmployeeResponse findById(Long id);

	List<EmployeeResponse> create(List<EmployeeCreateRequest> requests);

	EmployeeResponse update(Long id, EmployeeUpdateRequest request);

	void delete(Long id);

	List<EmployeeResponse> searchByName(String name);
}