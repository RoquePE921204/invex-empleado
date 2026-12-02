package com.example.invex.employees.request;

import java.time.LocalDate;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EmployeeCreateRequest {

	@NotBlank
	@Size(max = 100)
	private String firstName;

	@Size(max = 100)
	private String middleName;

	@NotBlank
	@Size(max = 100)
	private String paternalSurname;

	@Size(max = 100)
	private String maternalSurname;

	@NotNull
	@PositiveOrZero
	private Integer age;

	@NotBlank
	@Size(max = 20)
	private String sex;

	@NotNull
	@Past
	@Schema(description = "Employee birth date in dd-MM-yyyy format", type = "string", format = "dd-MM-yyyy", implementation = String.class, example = "dd-MM-yyyy")
	@JsonFormat(pattern = "dd-MM-yyyy")
	private LocalDate birthDate;

	@NotBlank
	@Size(max = 150)
	private String position;

	private Boolean active;
}