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
public class EmployeeUpdateRequest {

	@Size(max = 100)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	private String firstName;

	@Size(max = 100)
	private String middleName;

	@Size(max = 100)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	private String paternalSurname;

	@Size(max = 100)
	private String maternalSurname;

	@PositiveOrZero
	@JsonSetter(nulls = Nulls.FAIL)
	private Integer age;

	@Size(max = 20)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	private String sex;

	@Past
	@Schema(description = "Employee birth date in dd-MM-yyyy format", type = "string", format = "dd-MM-yyyy", implementation = String.class, example = "dd-MM-yyyy")
	@JsonFormat(pattern = "dd-MM-yyyy")
	@JsonSetter(nulls = Nulls.FAIL)
	private LocalDate birthDate;

	@Size(max = 150)
	@Pattern(regexp = "(?s).*\\S.*")
	@JsonSetter(nulls = Nulls.FAIL)
	private String position;

	@JsonSetter(nulls = Nulls.FAIL)
	private Boolean active;

	@JsonIgnore
	@Setter(AccessLevel.NONE)
	private boolean middleNameProvided;

	@JsonIgnore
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