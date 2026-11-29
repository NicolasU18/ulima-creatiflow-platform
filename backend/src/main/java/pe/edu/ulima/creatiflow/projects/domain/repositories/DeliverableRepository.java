package pe.edu.ulima.creatiflow.projects.domain.repositories;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectId;

import java.util.Collection;
import java.util.List;

/** PUERTO del repositorio de entregables. */
public interface DeliverableRepository {

    Deliverable save(Deliverable deliverable);

    List<Deliverable> findAllByProjectId(ProjectId projectId);

    List<Deliverable> findAllPendingByProjectIds(Collection<Long> projectIds);

    long countPendingByProjectId(ProjectId projectId);
}
