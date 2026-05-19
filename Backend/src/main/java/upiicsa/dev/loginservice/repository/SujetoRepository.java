package upiicsa.dev.loginservice.repository;

import upiicsa.dev.loginservice.entity.Sujeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SujetoRepository extends JpaRepository<Sujeto, Integer> {
}
