package pe.edu.ulima.creatiflow.projects.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.projects.domain.model.commands.CreateProjectCommand;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.CreateProjectResource;

/** Mundo REST -> mundo de la aplicación. El dueño viene del token, no del cuerpo. */
public class CreateProjectCommandFromResourceAssembler {

    public static CreateProjectCommand toCommandFromResource(Long freelancerId, CreateProjectResource resource) {
        return new CreateProjectCommand(freelancerId, resource.clienteId(), resource.nombre(), resource.descripcion(),
                resource.fechaInicio(), resource.fechaFin());
    }
}
