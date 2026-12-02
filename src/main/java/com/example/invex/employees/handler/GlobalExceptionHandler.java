package com.example.invex.employees.handler;

import java.time.Instant;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.example.invex.employees.exception.EmployeeNotFoundException;
import com.example.invex.employees.exception.InvalidEmployeeException;
import com.example.invex.employees.response.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EmployeeNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleEmployeeNotFound(EmployeeNotFoundException exception,
			HttpServletRequest request) {

		return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request, exception);
	}

	@ExceptionHandler(InvalidEmployeeException.class)
	public ResponseEntity<ErrorResponse> handleInvalidEmployee(InvalidEmployeeException exception,
			HttpServletRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request, exception);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception,
			HttpServletRequest request) {

		String message = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage()).collect(Collectors.joining("; "));

		return buildResponse(HttpStatus.BAD_REQUEST, message, request, exception);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleInvalidJson(HttpMessageNotReadableException exception,
			HttpServletRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid request body or data format", request, exception);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception,
			HttpServletRequest request) {

		String message = exception.getConstraintViolations().stream()
				.map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
				.collect(Collectors.joining("; "));

		return buildResponse(HttpStatus.BAD_REQUEST, message, request, exception);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception,
			HttpServletRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + exception.getName(), request,
				exception);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException exception,
			HttpServletRequest request) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Required parameter: " + exception.getParameterName(), request,
				exception);
	}

	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, HttpServletRequest request,
			Exception exception) {

		log.warn("HTTP {} - {} {} - {}", status.value(), request.getMethod(), request.getRequestURI(), message);

		log.debug("Exception details for {} {}", request.getMethod(), request.getRequestURI(), exception);

		ErrorResponse response = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message,
				request.getRequestURI());

		return ResponseEntity.status(status).body(response);
	}
}