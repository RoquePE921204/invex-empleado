package com.example.invex.employees.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {

	private static final String USERNAME = "test-user";
	private static final String PASSWORD = "test-password";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldRejectRequestWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/employees")).andExpect(status().isUnauthorized());
	}

	@Test
	void shouldRejectRequestWithInvalidPassword() throws Exception {
		mockMvc.perform(get("/employees").with(httpBasic(USERNAME, "invalid-password")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldRejectRequestWithInvalidUsername() throws Exception {
		mockMvc.perform(get("/employees").with(httpBasic("invalid-user", PASSWORD)))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldAllowRequestWithValidCredentials() throws Exception {
		mockMvc.perform(get("/employees").with(httpBasic(USERNAME, PASSWORD))).andExpect(status().isOk());
	}

	@Test
	void shouldAllowPublicAccessToApiDocumentation() throws Exception {
		mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
	}

	@Test
	void shouldAllowPublicAccessToHealthCheck() throws Exception {
		mockMvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
	}
}