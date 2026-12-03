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
	@Schema(description = "Employee first name", example = "Joseph", required = true)
	private String firstName;

	@Size(max = 100)
	@Schema(description = "Employee middle name", example = "James", nullable = true)
	private String middleName;

	@NotBlank
	@Size(max = 100)
	@Schema(description = "Employee paternal surname", example = "Joestar", required = true)
	private String paternalSurname;

	@Size(max = 100)
	@Schema(description = "Employee maternal surname", example = "Brown", nullable = true)
	private String maternalSurname;

	@NotNull
	@PositiveOrZero
	@Schema(description = "Employee age in years", example = "34", minimum = "0", required = true)
	private Integer age;

	@NotBlank
	@Size(max = 20)
	@Schema(description = "Employee sex", example = "Male", required = true)
	private String sex;

	@NotNull
	@Past
	@Schema(description = "Employee birth date in dd-MM-yyyy format", type = "string", format = "dd-MM-yyyy", implementation = String.class, example = "dd-MM-yyyy")
	@JsonFormat(pattern = "dd-MM-yyyy")
	private LocalDate birthDate;

	@NotBlank
	@Size(max = 150)
	@Schema(description = "Employee job position", example = "Java Developer", required = true)
	private String position;

	@Schema(description = "Employee active status. Defaults to true when omitted or null.", example = "true", defaultValue = "true", nullable = true)
	private Boolean active;
}