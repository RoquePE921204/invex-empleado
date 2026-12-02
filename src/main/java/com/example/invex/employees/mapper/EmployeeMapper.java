package com.example.invex.employees.mapper;

import org.springframework.stereotype.Component;

import com.example.invex.employees.entity.Employee;
import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;

@Component
public class EmployeeMapper {

	public Employee toEntity(EmployeeCreateRequest request) {

		Employee employee = new Employee();

		employee.setFirstName(request.getFirstName());
		employee.setMiddleName(request.getMiddleName());
		employee.setPaternalSurname(request.getPaternalSurname());
		employee.setMaternalSurname(request.getMaternalSurname());
		employee.setAge(request.getAge());
		employee.setSex(request.getSex());
		employee.setBirthDate(request.getBirthDate());
		employee.setPosition(request.getPosition());
		employee.setActive(request.getActive());

		return employee;
	}

	public EmployeeResponse toResponse(Employee employee) {

		return new EmployeeResponse(employee.getId(), employee.getFirstName(), employee.getMiddleName(),
				employee.getPaternalSurname(), employee.getMaternalSurname(), employee.getAge(), employee.getSex(),
				employee.getBirthDate(), employee.getPosition(), employee.getCreatedAt(), employee.getActive());
	}

	public void updateEntity(EmployeeUpdateRequest request, Employee employee) {

		if (request.getFirstName() != null) {
			employee.setFirstName(request.getFirstName());
		}

		if (request.isMiddleNameProvided()) {
			employee.setMiddleName(request.getMiddleName());
		}

		if (request.getPaternalSurname() != null) {
			employee.setPaternalSurname(request.getPaternalSurname());
		}

		if (request.isMaternalSurnameProvided()) {
			employee.setMaternalSurname(request.getMaternalSurname());
		}

		if (request.getAge() != null) {
			employee.setAge(request.getAge());
		}

		if (request.getSex() != null) {
			employee.setSex(request.getSex());
		}

		if (request.getBirthDate() != null) {
			employee.setBirthDate(request.getBirthDate());
		}

		if (request.getPosition() != null) {
			employee.setPosition(request.getPosition());
		}

		if (request.getActive() != null) {
			employee.setActive(request.getActive());
		}
	}
}