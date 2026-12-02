package com.example.invex.employees.exception;

public class InvalidEmployeeException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public InvalidEmployeeException(String message) {
		super(message);
	}

}
