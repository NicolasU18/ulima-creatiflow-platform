package pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.DeliverableStatus;
import pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.entities.DeliverableJpaEntity;

import java.util.Collection;
import java.util.List;

/** Repositorio de Spring Data sobre el modelo de persistencia. Solo lo usa el adaptador. */
public interface DeliverableJpaRepository extends JpaRepository<DeliverableJpaEntity, Long> {

    List<DeliverableJpaEntity> findAllByProyectoId(Long proyectoId);

    List<DeliverableJpaEntity> findAllByProyectoIdInAndEstado(Collection<Long> proyectoIds, DeliverableStatus estado);

    long countByProyectoIdAndEstado(Long proyectoId, DeliverableStatus estado);
}
