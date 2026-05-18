package com.clinica.application.service;

import com.clinica.application.RolCorrespondencia;
import com.clinica.application.dto.LoginAttemptResult;
import com.clinica.application.dto.LoginCommand;
import com.clinica.application.dto.LoginResponseDto;
import com.clinica.application.port.out.CredencialesReadPort;
import com.clinica.application.port.out.UsuarioPerfilReadPort;
import com.clinica.domain.model.CatEstatus;
import com.clinica.domain.model.CatRoles;
import com.clinica.domain.model.Credenciales;
import com.clinica.domain.model.PerfilLaboral;
import com.clinica.domain.model.Sujeto;
import com.clinica.infrastructure.security.JwtTokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthenticateUsuarioService {

	private final CredencialesReadPort credencialesReadPort;
	private final UsuarioPerfilReadPort usuarioPerfilReadPort;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;

	public AuthenticateUsuarioService(
			CredencialesReadPort credencialesReadPort,
			UsuarioPerfilReadPort usuarioPerfilReadPort,
			PasswordEncoder passwordEncoder,
			JwtTokenProvider jwtTokenProvider) {
		this.credencialesReadPort = credencialesReadPort;
		this.usuarioPerfilReadPort = usuarioPerfilReadPort;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenProvider = jwtTokenProvider;
	}

	public LoginAttemptResult autenticar(LoginCommand command) {
		if (command.username() == null || command.username().isBlank()
				|| command.password() == null || command.password().isBlank()
				|| command.rolSolicitado() == null || command.rolSolicitado().isBlank()) {
			return LoginAttemptResult.fail(HttpStatus.BAD_REQUEST, "CAMPOS_INCOMPLETOS",
					"Usuario, contraseña y rol son obligatorios.");
		}
		String rolKey = command.rolSolicitado().trim();
		if (!RolCorrespondencia.rolesClientePermitidos().contains(rolKey)) {
			return LoginAttemptResult.fail(HttpStatus.BAD_REQUEST, "ROL_NO_SOPORTADO",
					"El rol enviado no es válido para esta aplicación.");
		}

		Optional<Credenciales> credOpt = credencialesReadPort.findByUsername(command.username().trim());
		if (credOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.UNAUTHORIZED, "USUARIO_NO_ENCONTRADO",
					"No existe un usuario con esas credenciales.");
		}
		Credenciales cred = credOpt.get();
		if (!passwordMatches(command.password(), cred.getPasswordHash())) {
			return LoginAttemptResult.fail(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS",
					"Usuario o contraseña incorrectos.");
		}

		Integer idSujeto = cred.getIdSujeto();
		if (idSujeto == null) {
			return LoginAttemptResult.fail(HttpStatus.CONFLICT, "SUJETO_NO_VINCULADO",
					"La credencial no está vinculada a un sujeto en el sistema.");
		}

		Optional<Sujeto> sujetoOpt = usuarioPerfilReadPort.findSujetoById(idSujeto);
		if (sujetoOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.CONFLICT, "SUJETO_INEXISTENTE",
					"No se encontró el registro de persona asociado al usuario.");
		}
		Sujeto sujeto = sujetoOpt.get();

		Optional<CatEstatus> estatusOpt = usuarioPerfilReadPort.findEstatusById(sujeto.getIdEstatus());
		if (sujeto.getIdEstatus() != null && estatusOpt.isPresent()) {
			String nombreEstatus = estatusOpt.get().getNombre();
			if (nombreEstatus != null && !nombreEstatus.trim().equalsIgnoreCase("ACTIVO")) {
				return LoginAttemptResult.fail(HttpStatus.FORBIDDEN, "USUARIO_INACTIVO",
						"El usuario no está activo en el sistema. Contacte al administrador.");
			}
		}

		Optional<PerfilLaboral> perfilOpt = usuarioPerfilReadPort.findPerfilByIdSujeto(idSujeto);
		if (perfilOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.FORBIDDEN, "SIN_PERFIL_LABORAL",
					"El usuario no tiene perfil laboral asignado.");
		}
		PerfilLaboral perfil = perfilOpt.get();

		Optional<CatRoles> rolOpt = usuarioPerfilReadPort.findRolById(perfil.getIdRol());
		if (rolOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.CONFLICT, "ROL_NO_RESUELTO",
					"No se pudo resolver el rol del perfil laboral.");
		}
		String nombreRolBd = rolOpt.get().getNombreRol();
		if (!RolCorrespondencia.perfilCoincideConRolSolicitado(rolKey, nombreRolBd)) {
			return LoginAttemptResult.fail(HttpStatus.FORBIDDEN, "ROL_NO_CORRESPONDE",
					"El rol seleccionado no corresponde al perfil de este usuario.");
		}

		String nombreCompleto = buildNombreCompleto(sujeto);
		String rolApp = RolCorrespondencia.rolAplicacionDesdeNombreRol(nombreRolBd);
		String token = jwtTokenProvider.generateToken(
				cred.getUsername(),
				idSujeto,
				nombreRolBd,
				rolApp,
				nombreCompleto);

		long expSeconds = jwtTokenProvider.getExpirationMs() / 1000;
		LoginResponseDto.UsuarioSesionDto usuarioDto = new LoginResponseDto.UsuarioSesionDto(
				idSujeto,
				cred.getUsername(),
				nombreCompleto,
				nombreRolBd,
				rolApp,
				perfil.getIdSucursal());

		LoginResponseDto body = new LoginResponseDto(token, "Bearer", expSeconds, usuarioDto);
		return LoginAttemptResult.ok(body);
	}

	private boolean passwordMatches(String rawPassword, String storedHash) {
		if (storedHash == null) {
			return false;
		}
		String s = storedHash.trim();
		if (s.startsWith("$2a$") || s.startsWith("$2b$") || s.startsWith("$2y$")) {
			return passwordEncoder.matches(rawPassword, s);
		}
		return s.equals(rawPassword);
	}

	private static String buildNombreCompleto(Sujeto s) {
		StringBuilder b = new StringBuilder();
		if (s.getNombre() != null) {
			b.append(s.getNombre().trim());
		}
		if (s.getApellidoPaterno() != null && !s.getApellidoPaterno().isBlank()) {
			if (b.length() > 0) {
				b.append(' ');
			}
			b.append(s.getApellidoPaterno().trim());
		}
		if (s.getApellidoMaterno() != null && !s.getApellidoMaterno().isBlank()) {
			b.append(' ').append(s.getApellidoMaterno().trim());
		}
		String r = b.toString().trim();
		return r.isEmpty() ? "Usuario" : r;
	}
}
