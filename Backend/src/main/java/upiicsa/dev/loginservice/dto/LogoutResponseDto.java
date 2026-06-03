package upiicsa.dev.loginservice.dto;

/**
 * DTO para respuesta de logout.
 */
public record LogoutResponseDto(
		boolean success,
		String mensaje,
		Integer idSujeto
) {
	public static LogoutResponseDto success(Integer idSujeto) {
		return new LogoutResponseDto(true, "Sesión cerrada correctamente", idSujeto);
	}

	public static LogoutResponseDto error(String mensaje) {
		return new LogoutResponseDto(false, mensaje, null);
	}
}
