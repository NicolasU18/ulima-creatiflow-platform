package pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.adapters;

import org.springframework.stereotype.Repository;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ClientId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.repositories.ProjectRepository;
import pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.entities.ProjectJpaEntity;
import pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.repositories.ProjectJpaRepository;

import java.util.List;
import java.util.Optional;

/** ADAPTADOR del repositorio (dominio Project <-> persistencia ProjectJpaEntity). */
@Repository
public class ProjectRepositoryAdapter implements ProjectRepository {

    private final ProjectJpaRepository jpaRepository;

    public ProjectRepositoryAdapter(ProjectJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Project save(Project project) {
        // Al actualizar se carga la fila existente para conservar las columnas técnicas (created_at).
        var entity = project.getId() == null
                ? new ProjectJpaEntity()
                : jpaRepository.findById(project.getId()).orElseThrow();
        entity.setUsuarioId(project.getFreelancerId().value());
        entity.setClienteId(project.getClientId().value());
        entity.setNombre(project.getNombre());
        entity.setDescripcion(project.getDescripcion().isEmpty() ? null : project.getDescripcion());
        entity.setFechaInicio(project.getFechaInicio());
        entity.setFechaFin(project.getFechaFin());
        entity.setEstado(project.getEstado());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Project> findByIdAndFreelancerId(Long projectId, FreelancerId freelancerId) {
        return jpaRepository.findByIdAndUsuarioId(projectId, freelancerId.value()).map(this::toDomain);
    }

    @Override
    public List<Project> findAllByFreelancerId(FreelancerId freelancerId) {
        return jpaRepository.findAllByUsuarioId(freelancerId.value()).stream().map(this::toDomain).toList();
    }

    private Project toDomain(ProjectJpaEntity entity) {
        return Project.restore(entity.getId(), new FreelancerId(entity.getUsuarioId()), new ClientId(entity.getClienteId()),
                entity.getNombre(), entity.getDescripcion() == null ? "" : entity.getDescripcion(),
                entity.getFechaInicio(), entity.getFechaFin(), entity.getEstado());
    }
}
