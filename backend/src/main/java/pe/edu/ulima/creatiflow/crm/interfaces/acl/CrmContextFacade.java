package pe.edu.ulima.creatiflow.crm.interfaces.acl;

import org.springframework.stereotype.Service;
import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.queries.GetClientByIdQuery;
import pe.edu.ulima.creatiflow.crm.domain.services.ClientQueryService;

import java.util.Optional;

/**
 * ACL, lado proveedor: la ÚNICA puerta por la que otros contextos (projects) preguntan cosas a crm.
 * Devuelve tipos simples (String), nunca el agregado Client, para que el modelo de crm no se filtre.
 */
@Service
public class CrmContextFacade {

    private final ClientQueryService clientQueryService;

    public CrmContextFacade(ClientQueryService clientQueryService) {
        this.clientQueryService = clientQueryService;
    }

    /** @return el nombre del cliente si existe Y pertenece a ese freelancer; vacío en cualquier otro caso. */
    public Optional<String> fetchClientNameOwnedBy(Long clientId, Long freelancerId) {
        return clientQueryService.handle(new GetClientByIdQuery(clientId, freelancerId)).map(Client::getNombre);
    }
}
