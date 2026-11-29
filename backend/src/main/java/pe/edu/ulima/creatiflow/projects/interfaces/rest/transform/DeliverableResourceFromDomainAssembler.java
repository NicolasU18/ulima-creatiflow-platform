package pe.edu.ulima.creatiflow.projects.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.DeliverableResource;

/** Mundo del dominio -> mundo REST. */
public class DeliverableResourceFromDomainAssembler {

    public static DeliverableResource toResourceFromDomain(Deliverable deliverable) {
        return new DeliverableResource(
                deliverable.getId(),
                deliverable.getProjectId().value(),
                deliverable.getTitulo(),
                deliverable.getFechaEntrega(),
                deliverable.getEstado().name(),
                deliverable.getFechaMarcado());
    }
}
