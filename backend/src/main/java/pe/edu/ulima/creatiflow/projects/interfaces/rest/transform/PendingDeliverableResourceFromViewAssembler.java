package pe.edu.ulima.creatiflow.projects.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.projects.domain.model.readmodels.PendingDeliverableView;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.PendingDeliverableResource;

/** Modelo de lectura -> mundo REST. */
public class PendingDeliverableResourceFromViewAssembler {

    public static PendingDeliverableResource toResourceFromView(PendingDeliverableView view) {
        var deliverable = view.deliverable();
        return new PendingDeliverableResource(
                deliverable.getId(),
                deliverable.getProjectId().value(),
                deliverable.getTitulo(),
                deliverable.getFechaEntrega(),
                deliverable.getEstado().name(),
                deliverable.getFechaMarcado(),
                view.proyectoNombre(),
                view.clienteNombre());
    }
}
