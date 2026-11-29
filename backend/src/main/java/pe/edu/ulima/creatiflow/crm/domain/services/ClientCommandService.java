package pe.edu.ulima.creatiflow.crm.domain.services;

import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.commands.RegisterClientCommand;

public interface ClientCommandService {
    Client handle(RegisterClientCommand command);
}
