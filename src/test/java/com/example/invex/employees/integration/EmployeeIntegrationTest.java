package com.example.invex.employees.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.invex.employees.entity.Employee;
import com.example.invex.employees.repository.EmployeeRepository;
import com.example.invex.employees.request.EmployeeCreateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "test-user", roles = "USER")
class EmployeeIntegrationTest {

	private static final String BASE_URL = "/employees";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private EmployeeRepository employeeRepository;

	@BeforeEach
	void setUp() {
		employeeRepository.deleteAll();
	}

	@Test
	void shouldCreateAndRetrieveEmployee() throws Exception {
		Long id = createEmployee("Joseph", "James");
		mockMvc.perform(get(BASE_URL + "/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.firstName").value("Joseph")).andExpect(jsonPath("$.middleName").value("James"))
				.andExpect(jsonPath("$.active").value(true)).andExpect(jsonPath("$.createdAt").isNotEmpty())
				.andExpect(jsonPath("$.birthDate")
						.value(LocalDate.now().minusYears(30).format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))));

		assertEquals(1L, employeeRepository.count());
	}

	@Test
	void shouldCreateMultipleEmployees() throws Exception {
		List<EmployeeCreateRequest> requests = List.of(buildRequest("Joseph", "James"), buildRequest("Jane", "Mary"));
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(requests))).andExpect(status().isCreated())
				.andExpect(jsonPath("$.length()").value(2));

		assertEquals(2L, employeeRepository.count());
	}

	@Test
	void shouldRetrieveAllEmployees() throws Exception {
		createEmployee("Joseph", "James");
		createEmployee("Jane", "Mary");

		mockMvc.perform(get(BASE_URL)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void shouldUpdateEmployeePartially() throws Exception {
		Long id = createEmployee("Joseph", "James");
		mockMvc.perform(put(BASE_URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content("""
				{
				    "position": "Software Architect",
				    "active": false
				}
				""")).andExpect(status().isOk()).andExpect(jsonPath("$.position").value("Software Architect"))
				.andExpect(jsonPath("$.firstName").value("Joseph")).andExpect(jsonPath("$.middleName").value("James"))
				.andExpect(jsonPath("$.active").value(false));

		Employee employee = employeeRepository.findById(id).orElseThrow();

		assertEquals("Software Architect", employee.getPosition());
		assertFalse(employee.getActive());
	}

	@Test
	void shouldUpdateEmployeeCompletely() throws Exception {
		Long id = createEmployee("Joseph", "James");
		EmployeeCreateRequest request = buildRequest("Peter", "Robert");

		request.setPaternalSurname("Johnson");
		request.setMaternalSurname("Williams");
		request.setPosition("Project Manager");
		request.setActive(false);

		mockMvc.perform(put(BASE_URL + "/" + id).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("Peter")).andExpect(jsonPath("$.middleName").value("Robert"))
				.andExpect(jsonPath("$.paternalSurname").value("Johnson"))
				.andExpect(jsonPath("$.maternalSurname").value("Williams"))
				.andExpect(jsonPath("$.position").value("Project Manager"))
				.andExpect(jsonPath("$.active").value(false));

		Employee employee = employeeRepository.findById(id).orElseThrow();

		assertEquals("Peter", employee.getFirstName());
		assertEquals("Project Manager", employee.getPosition());
	}

	@Test
	void shouldRemoveOptionalFieldExplicitly() throws Exception {
		Long id = createEmployee("Joseph", "James");
		mockMvc.perform(put(BASE_URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content("""
				{
				    "middleName": null
				}
				""")).andExpect(status().isOk());

		Employee employee = employeeRepository.findById(id).orElseThrow();

		assertNull(employee.getMiddleName());
		assertEquals("Joseph", employee.getFirstName());
	}

	@Test
	void shouldSearchEmployeesByPartialName() throws Exception {
		createEmployee("Joseph", "James");
		createEmployee("Peter", "Johnny");
		createEmployee("Jane", "Mary");

		mockMvc.perform(get(BASE_URL + "/search").param("name", "jo")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void shouldDeleteEmployee() throws Exception {
		Long id = createEmployee("Joseph", "James");
		mockMvc.perform(delete(BASE_URL + "/" + id)).andExpect(status().isNoContent());
		assertFalse(employeeRepository.existsById(id));

		mockMvc.perform(get(BASE_URL + "/" + id)).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void shouldRejectInvalidEmployee() throws Exception {
		EmployeeCreateRequest request = buildRequest("Joseph", "James");

		request.setFirstName("");
		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());

		assertEquals(0L, employeeRepository.count());
	}

	@Test
	void shouldRejectEntireBatchWhenOneEmployeeIsInvalid() throws Exception {
		EmployeeCreateRequest validRequest = buildRequest("Joseph", "James");
		EmployeeCreateRequest invalidRequest = buildRequest("Jane", "Mary");

		invalidRequest.setAge(-1);

		mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(List.of(validRequest, invalidRequest))))
				.andExpect(status().isBadRequest());

		assertEquals(0L, employeeRepository.count());
	}

	@Test
	void shouldPreserveEmployeeAfterInvalidUpdate() throws Exception {
		Long id = createEmployee("Joseph", "James");
		mockMvc.perform(put(BASE_URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content("""
				{
				    "age": -1,
				    "position": "Manager"
				}
				""")).andExpect(status().isBadRequest());

		Employee employee = employeeRepository.findById(id).orElseThrow();

		assertEquals(30, employee.getAge());
		assertEquals("Java Developer", employee.getPosition());
	}

	private Long createEmployee(String firstName, String middleName) throws Exception {
		EmployeeCreateRequest request = buildRequest(firstName, middleName);
		MvcResult result = mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated()).andReturn();

		return objectMapper.readTree(result.getResponse().getContentAsString()).get(0).get("id").asLong();
	}

	private EmployeeCreateRequest buildRequest(String firstName, String middleName) {
		EmployeeCreateRequest request = new EmployeeCreateRequest();

		request.setFirstName(firstName);
		request.setMiddleName(middleName);
		request.setPaternalSurname("Joestar");
		request.setMaternalSurname("Brown");
		request.setAge(30);
		request.setSex("Male");
		request.setBirthDate(LocalDate.now().minusYears(30));
		request.setPosition("Java Developer");
		request.setActive(true);

		return request;
	}
}