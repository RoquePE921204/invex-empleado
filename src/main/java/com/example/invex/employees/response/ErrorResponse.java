package com.example.invex.employees.response;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Standard API error response")
public class ErrorResponse {

	@Schema(description = "Date and time when the error occurred", example = "2026-12-02T15:30:00Z")
	private final Instant timestamp;

	@Schema(description = "HTTP status code", example = "404")
	private final int status;

	@Schema(description = "HTTP status reason phrase", example = "Not Found")
	private final String error;

	@Schema(description = "Detailed error message", example = "Employee not found with ID: 99")
	private final String message;

	@Schema(description = "Requested API path", example = "/employees/99")
	private final String path;
}