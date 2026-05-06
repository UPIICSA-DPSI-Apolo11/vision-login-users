package com.clinica.infrastructure.repositories;

import com.clinica.domain.model.Credenciales;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CredencialesRepository extends JpaRepository<Credenciales, Integer> {
    Optional<Credenciales> findByUsername(String username);
}
