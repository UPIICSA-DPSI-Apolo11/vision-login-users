package upiicsa.dev.loginservice.config;

import java.util.Locale;
import java.util.Set;

public final class RolCorrespondencia {

	private RolCorrespondencia() {
	}

	public static boolean perfilCoincideConRolSolicitado(String rolCliente, String nombreRolBd) {
		if (nombreRolBd == null || rolCliente == null) {
			return false;
		}
		String n = nombreRolBd.trim().toUpperCase(Locale.ROOT);
		String key = rolCliente.trim().toLowerCase(Locale.ROOT);
		return switch (key) {
			case "admina1" -> matchesAny(n, "ADMINISTRADOR_A1", "ADMIN_A1", "JEFE");
			case "admina2" -> matchesAny(n, "ADMINISTRADOR_A2", "ADMIN_A2", "ENCARGADO", "ENCARGADO_SUCURSAL");
			case "optometrista" -> matchesAny(n, "OPTOMETRISTA");
			case "asesorventas", "asesor_ventas" -> matchesAny(n, "ASESOR_VENTAS", "ASESOR");
			case "tecnicobiselado", "tecnico_biselado", "tecnico_taller" -> matchesAny(n,
					"TECNICO_BISELADO", "TECNICO_TALLER", "TALLER", "TECNICO");
			default -> false;
		};
	}

	public static String rolAplicacionDesdeNombreRol(String nombreRolBd) {
		if (nombreRolBd == null) {
			return "Desconocido";
		}
		String u = nombreRolBd.trim().toUpperCase(Locale.ROOT);
		if (matchesAny(u, "ADMINISTRADOR_A1", "ADMIN_A1", "JEFE")) {
			return "AdminA1";
		}
		if (matchesAny(u, "ADMINISTRADOR_A2", "ADMIN_A2", "ENCARGADO", "ENCARGADO_SUCURSAL")) {
			return "AdminA2";
		}
		if (matchesAny(u, "OPTOMETRISTA")) {
			return "Optometrista";
		}
		if (matchesAny(u, "ASESOR_VENTAS", "ASESOR")) {
			return "AsesorVentas";
		}
		if (matchesAny(u, "TECNICO_BISELADO", "TECNICO_TALLER", "TALLER", "TECNICO")) {
			return "TecnicoBiselado";
		}
		return "Desconocido";
	}

	private static boolean matchesAny(String nombreUpper, String... candidatos) {
		for (String c : candidatos) {
			if (nombreUpper.equals(c.toUpperCase(Locale.ROOT))) {
				return true;
			}
		}
		return false;
	}

	public static Set<String> rolesClientePermitidos() {
		return Set.of("adminA1", "adminA2", "optometrista", "asesorVentas", "tecnicoBiselado");
	}
}
