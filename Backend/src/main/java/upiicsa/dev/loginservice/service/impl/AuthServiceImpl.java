package upiicsa.dev.loginservice.service.impl;

import upiicsa.dev.loginservice.config.JwtTokenProvider;
import upiicsa.dev.loginservice.config.RolCorrespondencia;
import upiicsa.dev.loginservice.dto.LoginAttemptResult;
import upiicsa.dev.loginservice.dto.LoginCommand;
import upiicsa.dev.loginservice.dto.LoginResponseDto;
import upiicsa.dev.loginservice.dto.LogoutResponseDto;
import upiicsa.dev.loginservice.dto.TokenValidationDto;
import upiicsa.dev.loginservice.entity.CatEstatus;
import upiicsa.dev.loginservice.entity.CatRoles;
import upiicsa.dev.loginservice.entity.Credenciales;
import upiicsa.dev.loginservice.entity.EstadoUsuario;
import upiicsa.dev.loginservice.entity.PerfilLaboral;
import upiicsa.dev.loginservice.entity.Sujeto;
import upiicsa.dev.loginservice.repository.CatEstatusRepository;
import upiicsa.dev.loginservice.repository.CatRolesRepository;
import upiicsa.dev.loginservice.repository.CredencialesRepository;
import upiicsa.dev.loginservice.repository.EstadoUsuarioRepository;
import upiicsa.dev.loginservice.repository.PerfilLaboralRepository;
import upiicsa.dev.loginservice.repository.SujetoRepository;
import upiicsa.dev.loginservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final CredencialesRepository credencialesRepository;
	private final SujetoRepository sujetoRepository;
	private final PerfilLaboralRepository perfilLaboralRepository;
	private final CatRolesRepository catRolesRepository;
	private final CatEstatusRepository catEstatusRepository;
	private final EstadoUsuarioRepository estadoUsuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;

	@Override
	public LoginAttemptResult autenticar(LoginCommand command) {
		// Validar campos requeridos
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

		// Buscar credenciales
		Optional<Credenciales> credOpt = credencialesRepository.findByUsername(command.username().trim());
		if (credOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.UNAUTHORIZED, "USUARIO_NO_ENCONTRADO",
					"No existe un usuario con esas credenciales.");
		}
		Credenciales cred = credOpt.get();

		// Validar contraseña
		if (!passwordMatches(command.password(), cred.getPasswordHash())) {
			return LoginAttemptResult.fail(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS",
					"Usuario o contraseña incorrectos.");
		}

		// Obtener sujeto
		Integer idSujeto = cred.getIdSujeto();
		if (idSujeto == null) {
			return LoginAttemptResult.fail(HttpStatus.CONFLICT, "SUJETO_NO_VINCULADO",
					"La credencial no está vinculada a un sujeto en el sistema.");
		}

		Optional<Sujeto> sujetoOpt = sujetoRepository.findById(idSujeto);
		if (sujetoOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.CONFLICT, "SUJETO_INEXISTENTE",
					"No se encontró el registro de persona asociado al usuario.");
		}
		Sujeto sujeto = sujetoOpt.get();

		// Validar estatus del usuario
		if (sujeto.getIdEstatus() != null) {
			Optional<CatEstatus> estatusOpt = catEstatusRepository.findById(sujeto.getIdEstatus());
			if (estatusOpt.isPresent()) {
				String nombreEstatus = estatusOpt.get().getNombre();
				if (nombreEstatus != null && !nombreEstatus.trim().equalsIgnoreCase("ACTIVO")) {
					return LoginAttemptResult.fail(HttpStatus.FORBIDDEN, "USUARIO_INACTIVO",
							"El usuario no está activo en el sistema. Contacte al administrador.");
				}
			}
		}

		// Obtener perfil laboral
		Optional<PerfilLaboral> perfilOpt = perfilLaboralRepository.findByIdSujeto(idSujeto);
		if (perfilOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.FORBIDDEN, "SIN_PERFIL_LABORAL",
					"El usuario no tiene perfil laboral asignado.");
		}
		PerfilLaboral perfil = perfilOpt.get();

		// Validar rol
		Optional<CatRoles> rolOpt = catRolesRepository.findById(perfil.getIdRol());
		if (rolOpt.isEmpty()) {
			return LoginAttemptResult.fail(HttpStatus.CONFLICT, "ROL_NO_RESUELTO",
					"No se pudo resolver el rol del perfil laboral.");
		}
		String nombreRolBd = rolOpt.get().getNombreRol();

		if (!RolCorrespondencia.perfilCoincideConRolSolicitado(rolKey, nombreRolBd)) {
			return LoginAttemptResult.fail(HttpStatus.FORBIDDEN, "ROL_NO_CORRESPONDE",
					"El rol seleccionado no corresponde al perfil de este usuario.");
		}

		// Generar token JWT
		String nombreCompleto = buildNombreCompleto(sujeto);
		String rolApp = RolCorrespondencia.rolAplicacionDesdeNombreRol(nombreRolBd);
		String token = jwtTokenProvider.generateToken(
				cred.getUsername(),
				idSujeto,
				nombreRolBd,
				rolApp,
				nombreCompleto);

		// Actualizar Estado_Usuario = DISPONIBLE
		updateEstadoUsuario(idSujeto, "DISPONIBLE");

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

	/**
	 * Actualiza o crea el Estado_Usuario para un sujeto.
	 */
	private void updateEstadoUsuario(Integer idSujeto, String estado) {
		Optional<EstadoUsuario> estadoOpt = estadoUsuarioRepository.findByIdSujeto(idSujeto);
		if (estadoOpt.isPresent()) {
			EstadoUsuario estado_user = estadoOpt.get();
			estado_user.setEstado(estado);
			estado_user.setFechaActualizacion(LocalDateTime.now());
			estadoUsuarioRepository.save(estado_user);
		} else {
			EstadoUsuario nuevoEstado = new EstadoUsuario(idSujeto, estado);
			estadoUsuarioRepository.save(nuevoEstado);
		}
	}

	/**
	 * Realiza logout de un usuario: actualiza Estado_Usuario = "DISPONIBLE"
	 */
	public LogoutResponseDto logout(Integer idSujeto) {
		if (idSujeto == null) {
			return LogoutResponseDto.error("ID de sujeto es requerido");
		}

		Optional<Sujeto> sujetoOpt = sujetoRepository.findById(idSujeto);
		if (sujetoOpt.isEmpty()) {
			return LogoutResponseDto.error("Usuario no encontrado");
		}

		// Actualizar Estado_Usuario = DISPONIBLE
		updateEstadoUsuario(idSujeto, "DISPONIBLE");

		return LogoutResponseDto.success(idSujeto);
	}

	/**
	 * Valida un token JWT y retorna información del usuario.
	 * Utilizado por LIMBO Service y otros servicios para verificar credibilidad de tokens.
	 */
	public TokenValidationDto validateToken(String token) {
		if (token == null || token.isBlank()) {
			return TokenValidationDto.invalid("Token vacío");
		}

		// Validar que el token sea válido
		if (!jwtTokenProvider.validateToken(token)) {
			return TokenValidationDto.invalid("Token inválido o expirado");
		}

		// Extraer información del token
		Integer idSujeto = jwtTokenProvider.getIdSujetoFromToken(token);
		if (idSujeto == null) {
			return TokenValidationDto.invalid("No se pudo extraer el ID del usuario del token");
		}

		String nombreRol = jwtTokenProvider.getNombreRolFromToken(token);
		String rolApp = jwtTokenProvider.getRolAppFromToken(token);

		// Obtener Estado_Usuario actual
		Optional<EstadoUsuario> estadoOpt = estadoUsuarioRepository.findByIdSujeto(idSujeto);
		String estado = estadoOpt.map(EstadoUsuario::getEstado).orElse("DESCONOCIDO");

		// Obtener ID de sucursal del perfil laboral
		Optional<PerfilLaboral> perfilOpt = perfilLaboralRepository.findByIdSujeto(idSujeto);
		Integer idSucursal = perfilOpt.map(PerfilLaboral::getIdSucursal).orElse(null);

		return TokenValidationDto.valid(idSujeto, nombreRol, rolApp, estado, idSucursal);
	}
}
