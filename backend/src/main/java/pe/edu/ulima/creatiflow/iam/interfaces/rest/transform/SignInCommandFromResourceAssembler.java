package pe.edu.ulima.creatiflow.iam.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignInCommand;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.SignInResource;

/** Mundo REST -> mundo de la aplicación. */
public class SignInCommandFromResourceAssembler {

    public static SignInCommand toCommandFromResource(SignInResource resource) {
        return new SignInCommand(resource.correo(), resource.password());
    }
}
