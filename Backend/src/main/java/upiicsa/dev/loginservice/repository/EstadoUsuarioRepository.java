package upiicsa.dev.loginservice.repository;

import upiicsa.dev.loginservice.entity.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstadoUsuarioRepository extends JpaRepository<EstadoUsuario, Integer> {
	Optional<EstadoUsuario> findByIdSujeto(Integer idSujeto);
}
