package pe.edu.ulima.creatiflow.projects.application.internal.outboundservices.acl;

import org.springframework.stereotype.Service;
import pe.edu.ulima.creatiflow.crm.interfaces.acl.CrmContextFacade;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ClientId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;

import java.util.Optional;

/**
 * ACL, lado consumidor: la ÚNICA clase de projects que conoce a crm.
 * Traduce los value objects de projects a los tipos simples que entiende la fachada de crm.
 */
@Service
public class ExternalCrmService {

    private final CrmContextFacade crmContextFacade;

    public ExternalCrmService(CrmContextFacade crmContextFacade) {
        this.crmContextFacade = crmContextFacade;
    }

    /** Nombre del cliente si pertenece al freelancer; vacío si no existe o es de otra cartera (HU-09 esc. 5). */
    public Optional<String> fetchClientNameOwnedBy(ClientId clientId, FreelancerId freelancerId) {
        return crmContextFacade.fetchClientNameOwnedBy(clientId.value(), freelancerId.value());
    }
}
