package pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.entities.ProjectJpaEntity;

import java.util.List;
import java.util.Optional;

/** Repositorio de Spring Data sobre el modelo de persistencia. Solo lo usa el adaptador. */
public interface ProjectJpaRepository extends JpaRepository<ProjectJpaEntity, Long> {

    Optional<ProjectJpaEntity> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<ProjectJpaEntity> findAllByUsuarioId(Long usuarioId);
}
