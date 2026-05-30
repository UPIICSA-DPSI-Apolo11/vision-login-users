package upiicsa.dev.loginservice.dto;

/**
 * DTO para la respuesta de validación de tokens.
 * Usado por LIMBO Service y otros servicios para verificar si un token es válido.
 */
public record TokenValidationDto(
		boolean valid,
		Integer idSujeto,
		String nombreRol,
		String rolAplicacion,
		String estado, // DISPONIBLE, OCUPADO, INACTIVO
		Integer idSucursal,
		String mensaje
) {
	// Constructor para token válido
	public static TokenValidationDto valid(Integer idSujeto, String nombreRol, String rolAplicacion, 
											String estado, Integer idSucursal) {
		return new TokenValidationDto(true, idSujeto, nombreRol, rolAplicacion, estado, idSucursal, "Token válido");
	}

	// Constructor para token inválido
	public static TokenValidationDto invalid(String mensaje) {
		return new TokenValidationDto(false, null, null, null, null, null, mensaje);
	}
}
