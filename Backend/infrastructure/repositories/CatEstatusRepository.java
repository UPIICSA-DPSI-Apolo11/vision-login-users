package com.clinica.infrastructure.repositories;

import com.clinica.domain.model.CatEstatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatEstatusRepository extends JpaRepository<CatEstatus, Integer> {
}
