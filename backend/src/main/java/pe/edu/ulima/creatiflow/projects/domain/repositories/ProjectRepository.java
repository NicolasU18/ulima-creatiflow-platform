package pe.edu.ulima.creatiflow.projects.domain.repositories;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;

import java.util.List;
import java.util.Optional;

/** PUERTO del repositorio. Toda búsqueda recibe el dueño: así nadie llega a proyectos ajenos. */
public interface ProjectRepository {

    Project save(Project project);

    Optional<Project> findByIdAndFreelancerId(Long projectId, FreelancerId freelancerId);

    List<Project> findAllByFreelancerId(FreelancerId freelancerId);
}
