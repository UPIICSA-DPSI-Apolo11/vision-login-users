package upiicsa.dev.loginservice.dto;

/**
 * DTO para solicitud de logout.
 */
public record LogoutRequestDto(
		Integer idSujeto,
		String token
) {
}
