package com.example.invex.employees.filter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import javax.servlet.FilterChain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(OutputCaptureExtension.class)
class RequestLoggingFilterTest {

	private RequestLoggingFilter filter;
	private MockHttpServletRequest request;
	private MockHttpServletResponse response;
	private FilterChain filterChain;

	@BeforeEach
	void setUp() {
		filter = new RequestLoggingFilter();
		request = new MockHttpServletRequest("GET", "/employees");
		response = new MockHttpServletResponse();
		filterChain = mock(FilterChain.class);
	}

	@Test
	void shouldLogAllowedHeaders(CapturedOutput output) throws Exception {
		request.addHeader("Content-Type", "application/json");
		request.addHeader("Accept", "application/json");
		request.addHeader("User-Agent", "PostmanRuntime");
		request.addHeader("Host", "localhost:8080");
		request.addHeader("Content-Length", "0");

		filter.doFilter(request, response, filterChain);

		String logs = output.getAll();

		assertTrue(logs.contains("GET /employees"));
		assertTrue(logs.contains("Content-Type=application/json"));
		assertTrue(logs.contains("Accept=application/json"));
		assertTrue(logs.contains("User-Agent=PostmanRuntime"));
		assertTrue(logs.contains("Host=localhost:8080"));
		assertTrue(logs.contains("Content-Length=0"));
	}

	@Test
	void shouldNotLogSensitiveHeaders(CapturedOutput output) throws Exception {
		request.addHeader("Accept", "application/json");
		request.addHeader("Authorization", "Bearer test-token");
		request.addHeader("Cookie", "session=test-session");
		request.addHeader("X-API-Key", "test-api-key");

		filter.doFilter(request, response, filterChain);

		String logs = output.getAll();

		assertTrue(logs.contains("Accept=application/json"));

		assertFalse(logs.contains("Authorization"));
		assertFalse(logs.contains("test-token"));
		assertFalse(logs.contains("Cookie="));
		assertFalse(logs.contains("test-session"));
		assertFalse(logs.contains("X-API-Key"));
		assertFalse(logs.contains("test-api-key"));
	}

	@Test
	void shouldContinueFilterChain() throws Exception {
		filter.doFilter(request, response, filterChain);
		verify(filterChain).doFilter(request, response);
	}

	@Test
	void shouldHandleRequestWithoutHeaders(CapturedOutput output) throws Exception {
		filter.doFilter(request, response, filterChain);

		assertTrue(output.getAll().contains("Headers: []"));
		verify(filterChain).doFilter(request, response);
	}

	@Test
	void shouldLogMultipleValuesForSameHeader(CapturedOutput output) throws Exception {
		request.addHeader("Accept", "application/json");
		request.addHeader("Accept", "application/xml");

		filter.doFilter(request, response, filterChain);

		assertTrue(output.getAll().contains("Accept=application/json, application/xml"));
	}

	@Test
	void shouldSanitizeHeaderValues(CapturedOutput output) throws Exception {
		request.addHeader("User-Agent", "Test\r\nClient");
		filter.doFilter(request, response, filterChain);

		assertTrue(output.getAll().contains("User-Agent=TestClient"));
		assertFalse(output.getAll().contains("Test\r\nClient"));
	}
}