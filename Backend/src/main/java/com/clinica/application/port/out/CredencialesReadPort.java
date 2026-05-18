package com.clinica.application.port.out;

import com.clinica.domain.model.Credenciales;

import java.util.Optional;

public interface CredencialesReadPort {
	Optional<Credenciales> findByUsername(String username);
}
