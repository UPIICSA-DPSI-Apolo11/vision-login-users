package com.clinica.infrastructure.controllers;

import com.clinica.application.dto.LoginCommand;
import com.clinica.application.service.AuthenticateUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login con validación de rol y emisión de JWT (Bearer).")
public class AuthController {

	private final AuthenticateUsuarioService authenticateUsuarioService;

	public AuthController(AuthenticateUsuarioService authenticateUsuarioService) {
		this.authenticateUsuarioService = authenticateUsuarioService;
	}

	@PostMapping("/login")
	@Operation(summary = "Iniciar sesión", description = "Valida usuario, contraseña y que el rol seleccionado coincida con Cat_Roles vía Perfil_Laboral.")
	@ApiResponse(responseCode = "200", description = "Sesión creada",
			content = @Content(schema = @Schema(implementation = LoginResponseDoc.class)))
	@ApiResponse(responseCode = "400", description = "Solicitud inválida")
	@ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
	@ApiResponse(responseCode = "403", description = "Rol no corresponde o usuario inactivo")
	public ResponseEntity<?> login(@RequestBody LoginHttpRequest request) {
		var result = authenticateUsuarioService.autenticar(
				new LoginCommand(request.username(), request.password(), request.role()));
		if (result.isSuccess()) {
			return ResponseEntity.ok(result.getResponse());
		}
		return ResponseEntity.status(result.getHttpStatus()).body(result.getError());
	}

	@Schema(name = "LoginRequest", description = "Credenciales y rol de la interfaz (debe existir en Perfil_Laboral).")
	public record LoginHttpRequest(
			@Schema(description = "Username en Credenciales.Username", example = "optometrista.demo")
			String username,
			@Schema(description = "Contraseña en texto o hash BCrypt en Password_Hash", example = "Cambiar123")
			String password,
			@Schema(description = "Rol UI: adminA1 | adminA2 | optometrista | asesorVentas | tecnicoBiselado", example = "optometrista")
			String role
	) {
	}

	@Schema(name = "LoginResponse", description = "Respuesta documentada (el cuerpo real usa LoginResponseDto).")
	private static class LoginResponseDoc {
		@SuppressWarnings("unused")
		public String accessToken;
		@SuppressWarnings("unused")
		public String tokenType;
		@SuppressWarnings("unused")
		public long expiresInSeconds;
	}
}
