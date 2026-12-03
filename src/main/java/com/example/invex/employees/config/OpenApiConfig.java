package com.example.invex.employees.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Employee Management API", version = "0.0.1-SNAPSHOT", description = "REST API for employee registration, retrieval, update, deletion and search."))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic", description = "HTTP Basic authentication required for employee management endpoints.")
public class OpenApiConfig {
}