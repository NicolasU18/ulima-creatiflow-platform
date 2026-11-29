package pe.edu.ulima.creatiflow.iam.interfaces.rest.resources;

/** Respuesta de sign-in: el token para la cabecera Authorization y los datos públicos del usuario. */
public record AuthenticatedUserResource(String token, UserResource user) {
}
