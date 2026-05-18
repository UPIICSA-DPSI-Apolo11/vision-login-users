package com.clinica.infrastructure.repositories;

import com.clinica.domain.model.PerfilLaboral;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PerfilLaboralRepository extends JpaRepository<PerfilLaboral, Integer> {
	Optional<PerfilLaboral> findByIdSujeto(Integer idSujeto);
}
