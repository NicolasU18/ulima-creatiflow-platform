package pe.edu.ulima.creatiflow.projects.domain.services;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.ChangeProjectStatusCommand;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.CreateProjectCommand;

public interface ProjectCommandService {
    Project handle(CreateProjectCommand command);

    Project handle(ChangeProjectStatusCommand command);
}
