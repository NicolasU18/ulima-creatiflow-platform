package pe.edu.ulima.creatiflow.shared.interfaces.rest;

/**
 * Nombre del atributo de la petición donde el interceptor de sesión deja el id del usuario autenticado.
 * Los controladores lo leen con @RequestAttribute(AuthenticatedRequest.USER_ID).
 * Así ningún contexto necesita conocer las clases de iam para saber quién hace la petición.
 */
public final class AuthenticatedRequest {

    public static final String USER_ID = "authenticatedUserId";

    private AuthenticatedRequest() {
    }
}
