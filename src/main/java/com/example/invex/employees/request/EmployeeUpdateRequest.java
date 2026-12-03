package com.example.invex.employees.request;

import java.time.LocalDate;

import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Employee update data. All fields are optional. Omitted fields remain unchanged.")
public class EmployeeUpdateRequest {

	@Size(max = 100)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	@Schema(description = "Employee first name", example = "Joseph")
	private String firstName;

	@Size(max = 100)
	@Schema(description = "Employee middle name. Set to null to remove the current value.", example = "James", nullable = true)
	private String middleName;

	@Size(max = 100)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	@Schema(description = "Employee paternal surname", example = "Joestar")
	private String paternalSurname;

	@Size(max = 100)
	@Schema(description = "Employee maternal surname. Set to null to remove the current value.", example = "Brown", nullable = true)
	private String maternalSurname;

	@PositiveOrZero
	@JsonSetter(nulls = Nulls.FAIL)
	@Schema(description = "Employee age in years", example = "34", minimum = "0")
	private Integer age;

	@Size(max = 20)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	@Schema(description = "Employee sex", example = "Male")
	private String sex;

	@Past
	@Schema(description = "Employee birth date in dd-MM-yyyy format", type = "string", format = "dd-MM-yyyy", implementation = String.class, example = "dd-MM-yyyy")
	@JsonFormat(pattern = "dd-MM-yyyy")
	@JsonSetter(nulls = Nulls.FAIL)
	private LocalDate birthDate;

	@Size(max = 150)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	@Schema(description = "Employee job position", example = "Senior Java Developer")
	private String position;

	@JsonSetter(nulls = Nulls.FAIL)
	@Schema(description = "Employee active status", example = "true")
	private Boolean active;

	@JsonIgnore
	@Schema(hidden = true)
	@Setter(AccessLevel.NONE)
	private boolean middleNameProvided;

	@JsonIgnore
	@Schema(hidden = true)
	@Setter(AccessLevel.NONE)
	private boolean maternalSurnameProvided;

	@JsonSetter("middleName")
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
		this.middleNameProvided = true;
	}

	@JsonSetter("maternalSurname")
	public void setMaternalSurname(String maternalSurname) {
		this.maternalSurname = maternalSurname;
		this.maternalSurnameProvided = true;
	}
}