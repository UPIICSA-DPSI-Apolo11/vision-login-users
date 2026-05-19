package upiicsa.dev.loginservice.repository;

import upiicsa.dev.loginservice.entity.Credenciales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CredencialesRepository extends JpaRepository<Credenciales, Integer> {
	Optional<Credenciales> findByUsername(String username);
}
