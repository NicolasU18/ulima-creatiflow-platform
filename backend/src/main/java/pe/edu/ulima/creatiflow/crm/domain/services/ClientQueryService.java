package pe.edu.ulima.creatiflow.crm.domain.services;

import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.queries.GetClientByIdQuery;
import pe.edu.ulima.creatiflow.crm.domain.model.queries.GetClientsQuery;

import java.util.List;
import java.util.Optional;

public interface ClientQueryService {
    List<Client> handle(GetClientsQuery query);

    Optional<Client> handle(GetClientByIdQuery query);
}
