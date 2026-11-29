package pe.edu.ulima.creatiflow.iam.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.UserResource;

/** Mundo del dominio -> mundo REST. Aquí se decide qué datos del usuario salen: nunca el hash. */
public class UserResourceFromDomainAssembler {

    public static UserResource toResourceFromDomain(User user) {
        return new UserResource(user.getId(), user.getNombre(), user.getCorreo());
    }
}
