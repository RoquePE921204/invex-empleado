package com.example.invex.employees.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.invex.employees.config.SecurityConfig;
import com.example.invex.employees.exception.EmployeeNotFoundException;
import com.example.invex.employees.exception.InvalidEmployeeException;
import com.example.invex.employees.request.EmployeeCreateRequest;
import com.example.invex.employees.request.EmployeeUpdateRequest;
import com.example.invex.employees.response.EmployeeResponse;
import com.example.invex.employees.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = EmployeeController.class, properties = {
		"spring.jackson.deserialization.accept-single-value-as-array=true" })
@ActiveProfiles("test")
@Import(SecurityConfig.class)
@WithMockUser(username = "test-user", roles = "USER")
class EmployeeControllerTest {

	private static final String BASE_URL = "/employees";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private EmployeeService employeeService;

	private EmployeeCreateRequest createRequest;
	private EmployeeResponse employeeResponse;

	@BeforeEach
	void setUp() {
		LocalDate birthDate = LocalDate.now().minusYears(30);

		createRequest = new EmployeeCreateRequest();
		createRequest.setFirstName("Joseph");
		createRequest.setPaternalSurname("Joestar");
		createRequest.setAge(30);
		createRequest.setSex("Male");
		createRequest.setBirthDate(birthDate);
		createRequest.setPosition("Java Developer");
		createRequest.setActive(true);

		employeeResponse = new EmployeeResponse(1L, "Joseph", null, "Joestar", null, 30, "Male", birthDate,
				"Java Developer", LocalDateTime.now(), true);
	}

	@Test
	void findAllShouldReturnOk() throws Exception {
		when(employeeService.findAll()).thenReturn(List.of(employeeResponse));
		mockMvc.perform(get(BASE_URL)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].firstName").value("Joseph"));

		verify(employeeService).findAll();
	}

	@Test
	void findByIdShouldReturnOk() throws Exception {
		when(employeeService.findById(1L)).thenReturn(employeeResponse);

		mockMvc.perform(get(BASE_URL + "/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.firstName").value("Joseph"));
	}

	@Test
	void findByIdShouldReturnNotFound() throws Exception {
		when(employeeService.findById(99L)).thenThrow(new EmployeeNotFoundException(99L));

		mockMvc.perform(get(BASE_URL + "/99")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Employee not found with ID: 99"))
				.andExpect(jsonPath("$.path").value(BASE_URL + "/99"));
	}

	@Test
	void findByIdShouldRejectInvalidParameter() throws Exception {
		mockMvc.perform(get(BASE_URL + "/abc")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));

		verifyNoInteractions(employeeService);
	}

	@Test
	void createShouldAcceptSingleEmployee() throws Exception {
		when(employeeService.create(anyList())).thenReturn(List.of(employeeResponse));
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createRequest))).andExpect(status().isCreated())
				.andExpect(jsonPath("$[0].id").value(1));

		verify(employeeService).create(argThat(requests -> requests.size() == 1));
	}

	@Test
	void createShouldAcceptMultipleEmployees() throws Exception {
		when(employeeService.create(anyList())).thenReturn(List.of(employeeResponse, employeeResponse));
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(List.of(createRequest, createRequest))))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.length()").value(2));

		verify(employeeService).create(argThat(requests -> requests.size() == 2));
	}

	@Test
	void createShouldRejectInvalidEmployee() throws Exception {
		createRequest.setFirstName("");
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createRequest))).andExpect(status().isBadRequest());

		verifyNoInteractions(employeeService);
	}

	@Test
	void createShouldRejectEmptyArray() throws Exception {
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("[]"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(employeeService);
	}

	@Test
	void createShouldRejectNullArrayElement() throws Exception {
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("[null]"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(employeeService);
	}

	@Test
	void createShouldRejectMalformedJson() throws Exception {
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("{invalid-json"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(employeeService);
	}

	@Test
	void updateShouldReturnOk() throws Exception {
		when(employeeService.update(eq(1L), any(EmployeeUpdateRequest.class))).thenReturn(employeeResponse);
		mockMvc.perform(put(BASE_URL + "/1").contentType(MediaType.APPLICATION_JSON).content("""
				{
				    "position": "Software Architect"
				}
				""")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));

		verify(employeeService).update(eq(1L), argThat(request -> "Software Architect".equals(request.getPosition())));
	}

	@Test
	void updateShouldRejectNullRequiredField() throws Exception {
		mockMvc.perform(put(BASE_URL + "/1").contentType(MediaType.APPLICATION_JSON).content("""
				{
				    "firstName": null
				}
				""")).andExpect(status().isBadRequest());

		verifyNoInteractions(employeeService);
	}

	@Test
	void deleteShouldReturnNoContent() throws Exception {
		mockMvc.perform(delete(BASE_URL + "/1")).andExpect(status().isNoContent()).andExpect(content().string(""));
		verify(employeeService).delete(1L);
	}

	@Test
	void deleteShouldReturnNotFound() throws Exception {
		doThrow(new EmployeeNotFoundException(99L)).when(employeeService).delete(99L);
		mockMvc.perform(delete(BASE_URL + "/99")).andExpect(status().isNotFound());
	}

	@Test
	void searchShouldReturnMatchingEmployees() throws Exception {
		when(employeeService.searchByName("Joseph")).thenReturn(List.of(employeeResponse));

		mockMvc.perform(get(BASE_URL + "/search").param("name", "Joseph")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].firstName").value("Joseph"));
	}

	@Test
	void searchShouldRejectMissingParameter() throws Exception {
		mockMvc.perform(get(BASE_URL + "/search")).andExpect(status().isBadRequest());
		verifyNoInteractions(employeeService);
	}

	@Test
	void searchShouldRejectBlankParameter() throws Exception {
		when(employeeService.searchByName(" "))
				.thenThrow(new InvalidEmployeeException("Employee name must not be empty"));

		mockMvc.perform(get(BASE_URL + "/search").param("name", " ")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}
}