package upiicsa.dev.loginservice.controller;

import upiicsa.dev.loginservice.dto.LoginCommand;
import upiicsa.dev.loginservice.dto.LogoutRequestDto;
import upiicsa.dev.loginservice.dto.LogoutResponseDto;
import upiicsa.dev.loginservice.dto.TokenValidationDto;
import upiicsa.dev.loginservice.service.AuthService;
import upiicsa.dev.loginservice.service.impl.AuthServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login con validación de rol y emisión de JWT (Bearer).")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final AuthServiceImpl authServiceImpl;

	@PostMapping("/login")
	@Operation(summary = "Iniciar sesión", description = "Valida usuario, contraseña y que el rol seleccionado coincida con Cat_Roles vía Perfil_Laboral.")
	@ApiResponse(responseCode = "200", description = "Sesión creada",
			content = @Content(schema = @Schema(implementation = LoginResponseDoc.class)))
	@ApiResponse(responseCode = "400", description = "Solicitud inválida")
	@ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
	@ApiResponse(responseCode = "403", description = "Rol no corresponde o usuario inactivo")
	public ResponseEntity<?> login(@RequestBody LoginHttpRequest request) {
		var result = authService.autenticar(
				new LoginCommand(request.username(), request.password(), request.role()));
		if (result.isSuccess()) {
			return ResponseEntity.ok(result.getResponse());
		}
		return ResponseEntity.status(result.getHttpStatus()).body(result.getError());
	}

	@PostMapping("/logout")
	@Operation(summary = "Cerrar sesión", description = "Marca el usuario como DISPONIBLE en Estado_Usuario.")
	@ApiResponse(responseCode = "200", description = "Sesión cerrada")
	@ApiResponse(responseCode = "400", description = "Solicitud inválida")
	public ResponseEntity<?> logout(@RequestBody LogoutRequestDto request) {
		LogoutResponseDto response = authServiceImpl.logout(request.idSujeto());
		if (response.success()) {
			return ResponseEntity.ok(response);
		}
		return ResponseEntity.badRequest().body(response);
	}

	@PostMapping("/validate")
	@Operation(summary = "Validar token JWT", description = "Valida un token JWT y retorna información del usuario y su estado. Usado por LIMBO para verificar tokens.")
	@ApiResponse(responseCode = "200", description = "Token válido",
			content = @Content(schema = @Schema(implementation = TokenValidationDto.class)))
	@ApiResponse(responseCode = "400", description = "Token inválido o expirado")
	public ResponseEntity<?> validateToken(@RequestParam String token) {
		TokenValidationDto response = authServiceImpl.validateToken(token);
		if (response.valid()) {
			return ResponseEntity.ok(response);
		}
		return ResponseEntity.badRequest().body(response);
	}

	@GetMapping("/validate")
	@Operation(summary = "Validar token JWT (GET)", description = "Valida un token JWT vía parámetro de query. Usado por LIMBO para verificar tokens.")
	@ApiResponse(responseCode = "200", description = "Token válido")
	@ApiResponse(responseCode = "400", description = "Token inválido o expirado")
	public ResponseEntity<?> validateTokenGet(@RequestParam String token) {
		TokenValidationDto response = authServiceImpl.validateToken(token);
		if (response.valid()) {
			return ResponseEntity.ok(response);
		}
		return ResponseEntity.badRequest().body(response);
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
