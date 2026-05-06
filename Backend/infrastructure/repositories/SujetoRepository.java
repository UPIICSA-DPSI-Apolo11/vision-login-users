package com.clinica.infrastructure.repositories;

import com.clinica.domain.model.Sujeto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SujetoRepository extends JpaRepository<Sujeto, Integer> {
}
