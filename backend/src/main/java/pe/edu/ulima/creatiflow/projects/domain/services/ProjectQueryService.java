package pe.edu.ulima.creatiflow.projects.domain.services;

import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetProjectByIdQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetProjectsQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.readmodels.ProjectView;

import java.util.List;
import java.util.Optional;

public interface ProjectQueryService {
    Optional<ProjectView> handle(GetProjectByIdQuery query);

    List<ProjectView> handle(GetProjectsQuery query);
}
