package com.clinica.application.port.out;

import com.clinica.domain.model.CatEstatus;
import com.clinica.domain.model.CatRoles;
import com.clinica.domain.model.PerfilLaboral;
import com.clinica.domain.model.Sujeto;

import java.util.Optional;

public interface UsuarioPerfilReadPort {
	Optional<Sujeto> findSujetoById(Integer idSujeto);
	Optional<PerfilLaboral> findPerfilByIdSujeto(Integer idSujeto);
	Optional<CatRoles> findRolById(Integer idRol);
	Optional<CatEstatus> findEstatusById(Integer idEstatus);
}
