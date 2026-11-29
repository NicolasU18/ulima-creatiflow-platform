package pe.edu.ulima.creatiflow.iam.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.iam.domain.model.valueobjects.AuthenticatedSession;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.AuthenticatedUserResource;

/** Mundo del dominio -> mundo REST. */
public class AuthenticatedUserResourceFromDomainAssembler {

    public static AuthenticatedUserResource toResourceFromDomain(AuthenticatedSession authenticated) {
        return new AuthenticatedUserResource(
                authenticated.session().getToken(),
                UserResourceFromDomainAssembler.toResourceFromDomain(authenticated.user()));
    }
}
