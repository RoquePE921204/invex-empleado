package com.example.invex.employees.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.invex.employees.entity.Employee;
import com.example.invex.employees.exception.EmployeeNotFoundException;
import com.example.invex.employees.exception.InvalidEmployeeException;
import com.example.invex.employees.mapper.EmployeeMapper;
import com.example.invex.employees.repository.EmployeeRepository;
import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

	@Mock
	private EmployeeRepository employeeRepository;

	@Mock
	private EmployeeMapper employeeMapper;

	@InjectMocks
	private EmployeeServiceImpl employeeService;

	private Employee employee;
	private EmployeeResponse employeeResponse;
	private EmployeeCreateRequest createRequest;
	private EmployeeUpdateRequest updateRequest;

	@BeforeEach
	void setUp() {
		LocalDate birthDate = LocalDate.now().minusYears(30);

		employee = new Employee();
		employee.setFirstName("Joseph");
		employee.setMiddleName("James");
		employee.setPaternalSurname("Joestar");
		employee.setMaternalSurname("Brown");
		employee.setAge(30);
		employee.setSex("Male");
		employee.setBirthDate(birthDate);
		employee.setPosition("Java Developer");
		employee.setActive(true);

		employeeResponse = new EmployeeResponse(1L, "Joseph", "James", "Joestar", "Brown", 30, "Male", birthDate,
				"Java Developer", LocalDateTime.now(), true);

		createRequest = new EmployeeCreateRequest();
		createRequest.setFirstName("Joseph");
		createRequest.setPaternalSurname("Joestar");
		createRequest.setAge(30);
		createRequest.setSex("Male");
		createRequest.setBirthDate(birthDate);
		createRequest.setPosition("Java Developer");

		updateRequest = new EmployeeUpdateRequest();
		updateRequest.setPosition("Senior Java Developer");
	}

	@Test
	void findAllShouldReturnEmployees() {
		when(employeeRepository.findAll()).thenReturn(List.of(employee));
		when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

		List<EmployeeResponse> result = employeeService.findAll();

		assertEquals(1, result.size());
		assertEquals("Joseph", result.get(0).getFirstName());

		verify(employeeRepository).findAll();
		verify(employeeMapper).toResponse(employee);
	}

	@Test
	void findAllShouldReturnEmptyList() {
		when(employeeRepository.findAll()).thenReturn(List.of());

		List<EmployeeResponse> result = employeeService.findAll();

		assertTrue(result.isEmpty());

		verify(employeeRepository).findAll();
		verifyNoInteractions(employeeMapper);
	}

	@Test
	void findByIdShouldReturnEmployee() {
		when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
		when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

		EmployeeResponse result = employeeService.findById(1L);

		assertEquals(1L, result.getId());
		assertEquals("Joseph", result.getFirstName());

		verify(employeeRepository).findById(1L);
	}

	@Test
	void findByIdShouldThrowExceptionWhenEmployeeDoesNotExist() {
		when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(EmployeeNotFoundException.class, () -> employeeService.findById(99L));

		verifyNoInteractions(employeeMapper);
	}

	@Test
	void findByIdShouldRejectInvalidId() {
		assertThrows(InvalidEmployeeException.class, () -> employeeService.findById(0L));
		assertThrows(InvalidEmployeeException.class, () -> employeeService.findById(-1L));
		assertThrows(InvalidEmployeeException.class, () -> employeeService.findById(null));

		verifyNoInteractions(employeeRepository, employeeMapper);
	}

	@Test
	void createShouldSaveEmployee() {
		when(employeeMapper.toEntity(createRequest)).thenReturn(employee);
		when(employeeRepository.saveAll(List.of(employee))).thenReturn(List.of(employee));
		when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

		List<EmployeeResponse> result = employeeService.create(List.of(createRequest));

		assertEquals(1, result.size());
		assertEquals("Joseph", result.get(0).getFirstName());

		verify(employeeRepository).saveAll(List.of(employee));
	}

	@Test
	void createShouldSaveMultipleEmployees() {
		EmployeeCreateRequest secondRequest = new EmployeeCreateRequest();

		Employee secondEmployee = new Employee();
		secondEmployee.setAge(25);
		secondEmployee.setBirthDate(LocalDate.now().minusYears(25));

		EmployeeResponse secondResponse = new EmployeeResponse(2L, "Jane", null, "Joestar", null, 25, "Female",
				secondEmployee.getBirthDate(), "Developer", LocalDateTime.now(), true);

		when(employeeMapper.toEntity(createRequest)).thenReturn(employee);
		when(employeeMapper.toEntity(secondRequest)).thenReturn(secondEmployee);
		when(employeeRepository.saveAll(List.of(employee, secondEmployee)))
				.thenReturn(List.of(employee, secondEmployee));
		when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);
		when(employeeMapper.toResponse(secondEmployee)).thenReturn(secondResponse);

		List<EmployeeResponse> result = employeeService.create(List.of(createRequest, secondRequest));

		assertEquals(2, result.size());
		assertEquals(1L, result.get(0).getId());
		assertEquals(2L, result.get(1).getId());

		verify(employeeRepository).saveAll(List.of(employee, secondEmployee));
	}

	@Test
	void createShouldRejectEmptyList() {
		assertThrows(InvalidEmployeeException.class, () -> employeeService.create(List.of()));
		verifyNoInteractions(employeeRepository, employeeMapper);
	}

	@Test
	void createShouldRejectNullList() {
		assertThrows(InvalidEmployeeException.class, () -> employeeService.create(null));
		verifyNoInteractions(employeeRepository, employeeMapper);
	}

	@Test
	void createShouldRejectNullEmployee() {
		assertThrows(InvalidEmployeeException.class, () -> employeeService.create(Arrays.asList(createRequest, null)));
		verifyNoInteractions(employeeRepository, employeeMapper);
	}

	@Test
	void createShouldRejectFutureBirthDate() {
		employee.setBirthDate(LocalDate.now().plusDays(1));
		when(employeeMapper.toEntity(createRequest)).thenReturn(employee);

		assertThrows(InvalidEmployeeException.class, () -> employeeService.create(List.of(createRequest)));
		verifyNoInteractions(employeeRepository);
	}

	@Test
	void createShouldRejectMissingBirthDate() {
		employee.setBirthDate(null);
		when(employeeMapper.toEntity(createRequest)).thenReturn(employee);

		assertThrows(InvalidEmployeeException.class, () -> employeeService.create(List.of(createRequest)));
		verifyNoInteractions(employeeRepository);
	}

	@Test
	void updateShouldReturnUpdatedEmployee() {
		when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

		doAnswer(invocation -> {
			employee.setPosition(updateRequest.getPosition());
			return null;
		}).when(employeeMapper).updateEntity(updateRequest, employee);

		when(employeeRepository.save(employee)).thenReturn(employee);

		EmployeeResponse updatedResponse = new EmployeeResponse(1L, "Joseph", "James", "Joestar", "Brown", 30, "Male",
				employee.getBirthDate(), "Senior Java Developer", LocalDateTime.now(), true);
		when(employeeMapper.toResponse(employee)).thenReturn(updatedResponse);

		EmployeeResponse result = employeeService.update(1L, updateRequest);
		assertEquals("Senior Java Developer", result.getPosition());

		verify(employeeMapper).updateEntity(updateRequest, employee);
		verify(employeeRepository).save(employee);
	}

	@Test
	void updateShouldRejectNonexistentEmployee() {
		when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(EmployeeNotFoundException.class, () -> employeeService.update(99L, updateRequest));

		verify(employeeRepository, never()).save(any());
		verifyNoInteractions(employeeMapper);
	}

	@Test
	void updateShouldRejectNullRequest() {
		assertThrows(InvalidEmployeeException.class, () -> employeeService.update(1L, null));
		verifyNoInteractions(employeeRepository, employeeMapper);
	}

	@Test
	void updateShouldRejectInvalidResultingEmployee() {
		when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

		doAnswer(invocation -> {
			employee.setBirthDate(LocalDate.now().plusDays(1));
			return null;
		}).when(employeeMapper).updateEntity(updateRequest, employee);

		assertThrows(InvalidEmployeeException.class, () -> employeeService.update(1L, updateRequest));

		verify(employeeRepository, never()).save(any());
		verify(employeeMapper, never()).toResponse(any());
	}

	@Test
	void deleteShouldRemoveEmployee() {
		when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
		employeeService.delete(1L);

		verify(employeeRepository).delete(employee);
	}

	@Test
	void deleteShouldRejectNonexistentEmployee() {
		when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(EmployeeNotFoundException.class, () -> employeeService.delete(99L));

		verify(employeeRepository, never()).delete(any());
	}

	@Test
	void searchByNameShouldReturnMatchingEmployees() {
		when(employeeRepository.searchByName("Joseph")).thenReturn(List.of(employee));
		when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

		List<EmployeeResponse> result = employeeService.searchByName(" Joseph ");

		assertEquals(1, result.size());
		assertEquals("Joseph", result.get(0).getFirstName());

		verify(employeeRepository).searchByName("Joseph");
	}

	@Test
	void searchByNameShouldReturnEmptyList() {
		when(employeeRepository.searchByName("Unknown")).thenReturn(List.of());
		List<EmployeeResponse> result = employeeService.searchByName("Unknown");
		assertTrue(result.isEmpty());

		verifyNoInteractions(employeeMapper);
	}

	@Test
	void searchByNameShouldRejectBlankName() {
		assertThrows(InvalidEmployeeException.class, () -> employeeService.searchByName(" "));
		assertThrows(InvalidEmployeeException.class, () -> employeeService.searchByName(""));
		assertThrows(InvalidEmployeeException.class, () -> employeeService.searchByName(null));

		verifyNoInteractions(employeeRepository, employeeMapper);
	}
}