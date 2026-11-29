package pe.edu.ulima.creatiflow.iam.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.ulima.creatiflow.iam.domain.model.queries.GetUserByIdQuery;
import pe.edu.ulima.creatiflow.iam.domain.services.UserQueryService;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.UserResource;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.transform.UserResourceFromDomainAssembler;
import pe.edu.ulima.creatiflow.shared.application.exceptions.UnauthorizedException;
import pe.edu.ulima.creatiflow.shared.interfaces.rest.AuthenticatedRequest;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "iam: datos del usuario de la sesión")
public class UsersController {

    private final UserQueryService queryService;

    public UsersController(UserQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/me")
    @Operation(summary = "Usuario de la sesión actual")
    public UserResource me(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId) {
        return queryService.handle(new GetUserByIdQuery(userId))
                .map(UserResourceFromDomainAssembler::toResourceFromDomain)
                .orElseThrow(() -> new UnauthorizedException("Debes iniciar sesión para continuar."));
    }
}
