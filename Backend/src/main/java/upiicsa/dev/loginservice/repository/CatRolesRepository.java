package upiicsa.dev.loginservice.repository;

import upiicsa.dev.loginservice.entity.CatRoles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CatRolesRepository extends JpaRepository<CatRoles, Integer> {
}
