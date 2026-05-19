package upiicsa.dev.loginservice.repository;

import upiicsa.dev.loginservice.entity.CatEstatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CatEstatusRepository extends JpaRepository<CatEstatus, Integer> {
}
