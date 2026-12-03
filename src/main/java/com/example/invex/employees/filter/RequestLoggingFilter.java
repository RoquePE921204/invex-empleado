package com.example.invex.employees.filter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

	private static final List<String> ALLOWED_HEADERS = List.of("Content-Type", "Accept", "User-Agent", "Host",
			"Content-Length");

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String headers = ALLOWED_HEADERS.stream().filter(header -> request.getHeader(header) != null)
				.map(header -> header + "="
						+ Collections.list(request.getHeaders(header)).stream()
								.map(value -> value.replaceAll("[\\r\\n]", "")).collect(Collectors.joining(", ")))
				.collect(Collectors.joining("; "));

		log.info("HTTP Request - {} {} - Headers: [{}]", request.getMethod(), request.getRequestURI(), headers);

		filterChain.doFilter(request, response);
	}
}