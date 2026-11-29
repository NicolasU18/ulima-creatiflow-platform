package pe.edu.ulima.creatiflow.projects.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.projects.domain.model.commands.RegisterDeliverableCommand;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.RegisterDeliverableResource;

/** Mundo REST -> mundo de la aplicación. */
public class RegisterDeliverableCommandFromResourceAssembler {

    public static RegisterDeliverableCommand toCommandFromResource(Long projectId, Long freelancerId,
                                                                   RegisterDeliverableResource resource) {
        return new RegisterDeliverableCommand(projectId, freelancerId, resource.titulo(), resource.fechaEntrega());
    }
}
