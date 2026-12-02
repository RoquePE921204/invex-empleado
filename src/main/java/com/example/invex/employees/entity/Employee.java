package com.example.invex.employees.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employees")
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "first_name", nullable = false)
	private String firstName;

	@Column(name = "middle_name")
	private String middleName;

	@Column(name = "paternal_surname", nullable = false)
	private String paternalSurname;

	@Column(name = "maternal_surname")
	private String maternalSurname;

	@Column(name = "age", nullable = false)
	private Integer age;

	@Column(name = "sex", nullable = false)
	private String sex;

	@Column(name = "birth_date", nullable = false)
	private LocalDate birthDate;

	@Column(name = "position", nullable = false)
	private String position;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "active", nullable = false)
	private Boolean active;

	@PrePersist
	private void prePersist() {
		this.createdAt = LocalDateTime.now();

		if (this.active == null) {
			this.active = true;
		}
	}
}