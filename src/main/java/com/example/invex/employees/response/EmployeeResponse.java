package com.example.invex.employees.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmployeeResponse {

	private final Long id;

	private final String firstName;

	private final String middleName;

	private final String paternalSurname;

	private final String maternalSurname;

	private final Integer age;

	private final String sex;

	@Schema(description = "Employee birth date in dd-MM-yyyy format", type = "string", format = "dd-MM-yyyy", implementation = String.class, example = "dd-MM-yyyy")
	@JsonFormat(pattern = "dd-MM-yyyy")
	private final LocalDate birthDate;

	private final String position;

	private final LocalDateTime createdAt;

	private final Boolean active;
}