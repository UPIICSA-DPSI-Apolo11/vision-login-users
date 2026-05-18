package com.clinica.infrastructure.adapter;

import com.clinica.application.port.out.CredencialesReadPort;
import com.clinica.application.port.out.UsuarioPerfilReadPort;
import com.clinica.domain.model.CatEstatus;
import com.clinica.domain.model.CatRoles;
import com.clinica.domain.model.Credenciales;
import com.clinica.domain.model.PerfilLaboral;
import com.clinica.domain.model.Sujeto;
import com.clinica.infrastructure.repositories.CatEstatusRepository;
import com.clinica.infrastructure.repositories.CatRolesRepository;
import com.clinica.infrastructure.repositories.CredencialesRepository;
import com.clinica.infrastructure.repositories.PerfilLaboralRepository;
import com.clinica.infrastructure.repositories.SujetoRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthPersistenceAdapter implements CredencialesReadPort, UsuarioPerfilReadPort {

	private final CredencialesRepository credencialesRepository;
	private final SujetoRepository sujetoRepository;
	private final PerfilLaboralRepository perfilLaboralRepository;
	private final CatRolesRepository catRolesRepository;
	private final CatEstatusRepository catEstatusRepository;

	public AuthPersistenceAdapter(
			CredencialesRepository credencialesRepository,
			SujetoRepository sujetoRepository,
			PerfilLaboralRepository perfilLaboralRepository,
			CatRolesRepository catRolesRepository,
			CatEstatusRepository catEstatusRepository) {
		this.credencialesRepository = credencialesRepository;
		this.sujetoRepository = sujetoRepository;
		this.perfilLaboralRepository = perfilLaboralRepository;
		this.catRolesRepository = catRolesRepository;
		this.catEstatusRepository = catEstatusRepository;
	}

	@Override
	public Optional<Credenciales> findByUsername(String username) {
		return credencialesRepository.findByUsername(username);
	}

	@Override
	public Optional<Sujeto> findSujetoById(Integer idSujeto) {
		return sujetoRepository.findById(idSujeto);
	}

	@Override
	public Optional<PerfilLaboral> findPerfilByIdSujeto(Integer idSujeto) {
		return perfilLaboralRepository.findByIdSujeto(idSujeto);
	}

	@Override
	public Optional<CatRoles> findRolById(Integer idRol) {
		if (idRol == null) {
			return Optional.empty();
		}
		return catRolesRepository.findById(idRol);
	}

	@Override
	public Optional<CatEstatus> findEstatusById(Integer idEstatus) {
		if (idEstatus == null) {
			return Optional.empty();
		}
		return catEstatusRepository.findById(idEstatus);
	}
}
