package pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.adapters;

import org.springframework.stereotype.Repository;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.DeliverableStatus;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectId;
import pe.edu.ulima.creatiflow.projects.domain.repositories.DeliverableRepository;
import pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.entities.DeliverableJpaEntity;
import pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.repositories.DeliverableJpaRepository;

import java.util.Collection;
import java.util.List;

/** ADAPTADOR del repositorio (dominio Deliverable <-> persistencia DeliverableJpaEntity). */
@Repository
public class DeliverableRepositoryAdapter implements DeliverableRepository {

    private final DeliverableJpaRepository jpaRepository;

    public DeliverableRepositoryAdapter(DeliverableJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Deliverable save(Deliverable deliverable) {
        var entity = deliverable.getId() == null
                ? new DeliverableJpaEntity()
                : jpaRepository.findById(deliverable.getId()).orElseThrow();
        entity.setProyectoId(deliverable.getProjectId().value());
        entity.setTitulo(deliverable.getTitulo());
        entity.setFechaEntrega(deliverable.getFechaEntrega());
        entity.setEstado(deliverable.getEstado());
        entity.setFechaMarcado(deliverable.getFechaMarcado());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<Deliverable> findAllByProjectId(ProjectId projectId) {
        return jpaRepository.findAllByProyectoId(projectId.value()).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Deliverable> findAllPendingByProjectIds(Collection<Long> projectIds) {
        return jpaRepository.findAllByProyectoIdInAndEstado(projectIds, DeliverableStatus.PENDIENTE).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public long countPendingByProjectId(ProjectId projectId) {
        return jpaRepository.countByProyectoIdAndEstado(projectId.value(), DeliverableStatus.PENDIENTE);
    }

    private Deliverable toDomain(DeliverableJpaEntity entity) {
        return Deliverable.restore(entity.getId(), new ProjectId(entity.getProyectoId()), entity.getTitulo(),
                entity.getFechaEntrega(), entity.getEstado(), entity.getFechaMarcado());
    }
}
