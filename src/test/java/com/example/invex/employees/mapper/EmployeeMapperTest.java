package com.example.invex.employees.mapper;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.invex.employees.entity.Employee;
import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;

class EmployeeMapperTest {

	private EmployeeMapper employeeMapper;
	private Employee employee;
	private EmployeeCreateRequest createRequest;

	@BeforeEach
	void setUp() {
		employeeMapper = new EmployeeMapper();

		createRequest = new EmployeeCreateRequest();
		createRequest.setFirstName("Joseph");
		createRequest.setMiddleName("James");
		createRequest.setPaternalSurname("Joestar");
		createRequest.setMaternalSurname("Brown");
		createRequest.setAge(30);
		createRequest.setSex("Male");
		createRequest.setBirthDate(LocalDate.now().minusYears(30));
		createRequest.setPosition("Java Developer");
		createRequest.setActive(true);

		employee = employeeMapper.toEntity(createRequest);
	}

	@Test
	void toEntityShouldMapAllFields() {
		Employee result = employeeMapper.toEntity(createRequest);

		assertAll(() -> assertNull(result.getId()),
				() -> assertEquals(createRequest.getFirstName(), result.getFirstName()),
				() -> assertEquals(createRequest.getMiddleName(), result.getMiddleName()),
				() -> assertEquals(createRequest.getPaternalSurname(), result.getPaternalSurname()),
				() -> assertEquals(createRequest.getMaternalSurname(), result.getMaternalSurname()),
				() -> assertEquals(createRequest.getAge(), result.getAge()),
				() -> assertEquals(createRequest.getSex(), result.getSex()),
				() -> assertEquals(createRequest.getBirthDate(), result.getBirthDate()),
				() -> assertEquals(createRequest.getPosition(), result.getPosition()),
				() -> assertEquals(createRequest.getActive(), result.getActive()),
				() -> assertNull(result.getCreatedAt()));
	}

	@Test
	void toResponseShouldMapAllFields() {
		EmployeeResponse result = employeeMapper.toResponse(employee);

		assertAll(() -> assertEquals(employee.getId(), result.getId()),
				() -> assertEquals(employee.getFirstName(), result.getFirstName()),
				() -> assertEquals(employee.getMiddleName(), result.getMiddleName()),
				() -> assertEquals(employee.getPaternalSurname(), result.getPaternalSurname()),
				() -> assertEquals(employee.getMaternalSurname(), result.getMaternalSurname()),
				() -> assertEquals(employee.getAge(), result.getAge()),
				() -> assertEquals(employee.getSex(), result.getSex()),
				() -> assertEquals(employee.getBirthDate(), result.getBirthDate()),
				() -> assertEquals(employee.getPosition(), result.getPosition()),
				() -> assertEquals(employee.getCreatedAt(), result.getCreatedAt()),
				() -> assertEquals(employee.getActive(), result.getActive()));
	}

	@Test
	void updateEntityShouldUpdateProvidedFieldsOnly() {
		EmployeeUpdateRequest request = new EmployeeUpdateRequest();

		request.setPosition("Software Architect");
		employeeMapper.updateEntity(request, employee);

		assertAll(() -> assertEquals("Software Architect", employee.getPosition()),
				() -> assertEquals("Joseph", employee.getFirstName()),
				() -> assertEquals("James", employee.getMiddleName()),
				() -> assertEquals("Brown", employee.getMaternalSurname()), () -> assertEquals(30, employee.getAge()));
	}

	@Test
	void updateEntityShouldAllowRemovingMiddleName() {
		EmployeeUpdateRequest request = new EmployeeUpdateRequest();
		request.setMiddleName(null);

		employeeMapper.updateEntity(request, employee);

		assertNull(employee.getMiddleName());
		assertEquals("Brown", employee.getMaternalSurname());
	}

	@Test
	void updateEntityShouldAllowRemovingMaternalSurname() {
		EmployeeUpdateRequest request = new EmployeeUpdateRequest();
		request.setMaternalSurname(null);

		employeeMapper.updateEntity(request, employee);

		assertNull(employee.getMaternalSurname());
		assertEquals("James", employee.getMiddleName());
	}

	@Test
	void updateEntityShouldAllowSettingActiveToFalse() {
		EmployeeUpdateRequest request = new EmployeeUpdateRequest();
		request.setActive(false);

		employeeMapper.updateEntity(request, employee);
		assertFalse(employee.getActive());
	}

	@Test
	void updateEntityShouldPreserveFieldsWhenRequestIsEmpty() {
		EmployeeUpdateRequest request = new EmployeeUpdateRequest();
		employeeMapper.updateEntity(request, employee);

		assertAll(() -> assertEquals("Joseph", employee.getFirstName()),
				() -> assertEquals("James", employee.getMiddleName()),
				() -> assertEquals("Joestar", employee.getPaternalSurname()),
				() -> assertEquals("Brown", employee.getMaternalSurname()),
				() -> assertEquals("Java Developer", employee.getPosition()), () -> assertTrue(employee.getActive()));
	}
}