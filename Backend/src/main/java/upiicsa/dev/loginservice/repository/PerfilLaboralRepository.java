package upiicsa.dev.loginservice.repository;

import upiicsa.dev.loginservice.entity.PerfilLaboral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PerfilLaboralRepository extends JpaRepository<PerfilLaboral, Integer> {
	Optional<PerfilLaboral> findByIdSujeto(Integer idSujeto);
}
