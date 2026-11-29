package pe.edu.ulima.creatiflow.crm.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.interfaces.rest.resources.ClientResource;

/** Mundo del dominio -> mundo REST. */
public class ClientResourceFromDomainAssembler {

    public static ClientResource toResourceFromDomain(Client client) {
        return new ClientResource(client.getId(), client.getNombre(), client.getEmpresa(),
                client.getCorreo(), client.getTelefono(), client.getNotas());
    }
}
