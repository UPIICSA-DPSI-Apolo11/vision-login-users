package upiicsa.dev.loginservice.dto;

public record LoginResponseDto(
		String accessToken,
		String tokenType,
		long expiresInSeconds,
		UsuarioSesionDto usuario
) {
	public record UsuarioSesionDto(
			Integer idSujeto,
			String username,
			String nombreCompleto,
			String rolSistema,
			String rolAplicacion,
			Integer idSucursal
	) {
	}
}
