package pe.edu.ulima.creatiflow.crm.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.crm.domain.model.commands.RegisterClientCommand;
import pe.edu.ulima.creatiflow.crm.interfaces.rest.resources.RegisterClientResource;

/** Mundo REST -> mundo de la aplicación. El dueño viene del token, no del cuerpo. */
public class RegisterClientCommandFromResourceAssembler {

    public static RegisterClientCommand toCommandFromResource(Long freelancerId, RegisterClientResource resource) {
        return new RegisterClientCommand(freelancerId, resource.nombre(), resource.empresa(),
                resource.correo(), resource.telefono(), resource.notas());
    }
}
