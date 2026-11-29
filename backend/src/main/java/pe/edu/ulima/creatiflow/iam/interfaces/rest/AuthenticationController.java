package pe.edu.ulima.creatiflow.iam.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignOutCommand;
import pe.edu.ulima.creatiflow.iam.domain.services.UserCommandService;
import pe.edu.ulima.creatiflow.iam.infrastructure.authorization.BearerTokenAuthorizationInterceptor;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.AuthenticatedUserResource;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.SignInResource;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.SignUpResource;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.resources.UserResource;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.transform.AuthenticatedUserResourceFromDomainAssembler;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.transform.SignInCommandFromResourceAssembler;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.transform.SignUpCommandFromResourceAssembler;
import pe.edu.ulima.creatiflow.iam.interfaces.rest.transform.UserResourceFromDomainAssembler;

/** Open Host Service (REST) del contexto iam: registro, inicio y cierre de sesión. */
@RestController
@RequestMapping("/api/v1/authentication")
@Tag(name = "Authentication", description = "iam: registro (HU-01) e inicio de sesión (HU-02)")
public class AuthenticationController {

    private final UserCommandService commandService;

    public AuthenticationController(UserCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping("/sign-up")
    @Operation(summary = "Registrar usuario (HU-01)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = {
                    @ExampleObject(name = "Registro exitoso",
                            value = "{\"nombre\": \"Ana Torres\", \"correo\": \"ana@correo.com\", \"password\": \"Clave2026\"}"),
                    @ExampleObject(name = "ERROR 400: contraseña corta",
                            value = "{\"nombre\": \"Ana\", \"correo\": \"ana2@correo.com\", \"password\": \"Clave1\"}"),
                    @ExampleObject(name = "ERROR 400: correo sin arroba",
                            value = "{\"nombre\": \"Ana\", \"correo\": \"ana-sin-arroba\", \"password\": \"Clave2026\"}")
            }))
    public ResponseEntity<UserResource> signUp(@RequestBody SignUpResource resource) {
        var user = commandService.handle(SignUpCommandFromResourceAssembler.toCommandFromResource(resource));
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResourceFromDomainAssembler.toResourceFromDomain(user));
    }

    @PostMapping("/sign-in")
    @Operation(summary = "Iniciar sesión (HU-02)", description = "Devuelve un token. Úsalo en el botón Authorize de Swagger.")
    public AuthenticatedUserResource signIn(@RequestBody SignInResource resource) {
        var authenticated = commandService.handle(SignInCommandFromResourceAssembler.toCommandFromResource(resource));
        return AuthenticatedUserResourceFromDomainAssembler.toResourceFromDomain(authenticated);
    }

    @PostMapping("/sign-out")
    @Operation(summary = "Cerrar sesión", description = "El token deja de servir.")
    public ResponseEntity<Void> signOut(HttpServletRequest request) {
        commandService.handle(new SignOutCommand(BearerTokenAuthorizationInterceptor.tokenOf(request)));
        return ResponseEntity.noContent().build();
    }
}
