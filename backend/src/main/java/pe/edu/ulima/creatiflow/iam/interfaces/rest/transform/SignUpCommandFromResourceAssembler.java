package pe.edu.ulima.creatiflow.iam.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignUpCommand;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.SignUpResource;

/** Mundo REST -> mundo de la aplicación. */
public class SignUpCommandFromResourceAssembler {

    public static SignUpCommand toCommandFromResource(SignUpResource resource) {
        return new SignUpCommand(resource.nombre(), resource.correo(), resource.password());
    }
}
