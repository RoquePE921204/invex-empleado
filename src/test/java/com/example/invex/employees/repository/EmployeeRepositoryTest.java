package com.example.invex.employees.repository;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.invex.employees.entity.Employee;

@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

	@Autowired
	private EmployeeRepository employeeRepository;

	@BeforeEach
	void setUp() {
		employeeRepository.deleteAll();
	}

	@Test
	void saveShouldGenerateIdAndCreationDate() {
		Employee employee = createEmployee("Joseph", "James");
		employee.setActive(null);
		Employee savedEmployee = employeeRepository.saveAndFlush(employee);

		assertAll(() -> assertNotNull(savedEmployee.getId()), () -> assertNotNull(savedEmployee.getCreatedAt()),
				() -> assertTrue(savedEmployee.getActive()));
	}

	@Test
	void findByIdShouldReturnPersistedEmployee() {
		Employee employee = employeeRepository.saveAndFlush(createEmployee("Joseph", "James"));
		Employee result = employeeRepository.findById(employee.getId()).orElseThrow();

		assertEquals("Joseph", result.getFirstName());
		assertEquals("James", result.getMiddleName());
	}

	@Test
	void saveAllShouldPersistMultipleEmployees() {
		employeeRepository.saveAllAndFlush(List.of(createEmployee("Joseph", "James"), createEmployee("Jane", "Mary")));
		assertEquals(2L, employeeRepository.count());
	}

	@Test
	void searchByNameShouldMatchPartialFirstName() {
		employeeRepository.saveAllAndFlush(List.of(createEmployee("Joseph", "James"), createEmployee("Johnny", null),
				createEmployee("Peter", null)));

		List<Employee> result = employeeRepository.searchByName("Jo");

		assertEquals(2, result.size());
	}

	@Test
	void searchByNameShouldIgnoreCase() {
		employeeRepository.saveAndFlush(createEmployee("Joseph", "James"));
		List<Employee> result = employeeRepository.searchByName("Joseph");

		assertEquals(1, result.size());
		assertEquals("Joseph", result.get(0).getFirstName());
	}

	@Test
	void searchByNameShouldMatchMiddleName() {
		employeeRepository.saveAndFlush(createEmployee("Peter", "Joseph"));
		List<Employee> result = employeeRepository.searchByName("Joseph");

		assertEquals(1, result.size());
		assertEquals("Peter", result.get(0).getFirstName());
	}

	@Test
	void searchByNameShouldReturnEmptyList() {
		employeeRepository.saveAndFlush(createEmployee("Joseph", "James"));
		List<Employee> result = employeeRepository.searchByName("Unknown");

		assertTrue(result.isEmpty());
	}

	@Test
	void deleteShouldRemovePersistedEmployee() {
		Employee employee = employeeRepository.saveAndFlush(createEmployee("Joseph", "James"));
		Long id = employee.getId();

		employeeRepository.delete(employee);
		employeeRepository.flush();

		assertFalse(employeeRepository.existsById(id));
	}

	private Employee createEmployee(String firstName, String middleName) {
		Employee employee = new Employee();

		employee.setFirstName(firstName);
		employee.setMiddleName(middleName);
		employee.setPaternalSurname("Joestar");
		employee.setMaternalSurname("Brown");
		employee.setAge(30);
		employee.setSex("Male");
		employee.setBirthDate(LocalDate.now().minusYears(30));
		employee.setPosition("Java Developer");
		employee.setActive(true);

		return employee;
	}
}