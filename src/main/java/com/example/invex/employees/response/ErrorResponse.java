package com.example.invex.employees.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ErrorResponse {

	private final Instant timestamp;
	private final int status;
	private final String error;
	private final String message;
	private final String path;

}