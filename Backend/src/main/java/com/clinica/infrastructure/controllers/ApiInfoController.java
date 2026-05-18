package com.clinica.infrastructure.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Sistema", description = "Comprobaciones básicas del API")
public class ApiInfoController {

	@GetMapping("/health")
	@Operation(summary = "Estado del servicio")
	public Map<String, String> health() {
		return Map.of("status", "UP", "service", "SIGCAO-backend");
	}
}
