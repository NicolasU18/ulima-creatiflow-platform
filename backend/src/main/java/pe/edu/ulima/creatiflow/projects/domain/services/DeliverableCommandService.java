package pe.edu.ulima.creatiflow.projects.domain.services;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.RegisterDeliverableCommand;

public interface DeliverableCommandService {
    Deliverable handle(RegisterDeliverableCommand command);
}
