package pe.edu.ulima.creatiflow.iam.infrastructure.authorization;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import pe.edu.ulima.creatiflow.iam.domain.model.queries.GetUserIdBySessionTokenQuery;
import pe.edu.ulima.creatiflow.iam.domain.services.UserQueryService;
import pe.edu.ulima.creatiflow.shared.application.exceptions.UnauthorizedException;
import pe.edu.ulima.creatiflow.shared.interfaces.rest.AuthenticatedRequest;

/**
 * Protege las rutas privadas (HU-02 esc. 3): sin un token vigente en "Authorization: Bearer ..." responde 401.
 * Si el token es válido, deja el id del usuario en la petición; los controladores lo leen y filtran
 * TODO por ese usuario (aislamiento de datos entre freelancers).
 */
@Component
public class BearerTokenAuthorizationInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final UserQueryService userQueryService;

    public BearerTokenAuthorizationInterceptor(UserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        var userId = userQueryService.handle(new GetUserIdBySessionTokenQuery(tokenOf(request)))
                .orElseThrow(() -> new UnauthorizedException("Debes iniciar sesión para continuar."));
        request.setAttribute(AuthenticatedRequest.USER_ID, userId);
        return true;
    }

    /** Extrae el token de la cabecera "Authorization: Bearer <token>". */
    public static String tokenOf(HttpServletRequest request) {
        var header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return header.substring(BEARER_PREFIX.length()).trim();
    }
}
