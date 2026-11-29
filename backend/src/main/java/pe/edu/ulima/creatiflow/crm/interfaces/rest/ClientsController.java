package pe.edu.ulima.creatiflow.crm.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.ulima.creatiflow.crm.domain.model.queries.GetClientsQuery;
import pe.edu.ulima.creatiflow.crm.domain.services.ClientCommandService;
import pe.edu.ulima.creatiflow.crm.domain.services.ClientQueryService;
import pe.edu.ulima.creatiflow.crm.interfaces.rest.resources.ClientResource;
import pe.edu.ulima.creatiflow.crm.interfaces.rest.resources.RegisterClientResource;
import pe.edu.ulima.creatiflow.crm.interfaces.rest.transform.ClientResourceFromDomainAssembler;
import pe.edu.ulima.creatiflow.crm.interfaces.rest.transform.RegisterClientCommandFromResourceAssembler;
import pe.edu.ulima.creatiflow.shared.interfaces.rest.AuthenticatedRequest;

import java.util.List;

/** Open Host Service (REST) del contexto crm: la cartera de clientes del freelancer de la sesión. */
@RestController
@RequestMapping("/api/v1/clients")
@Tag(name = "Clients", description = "crm: registrar (HU-05) y consultar/buscar clientes (HU-06)")
public class ClientsController {

    private final ClientCommandService commandService;
    private final ClientQueryService queryService;

    public ClientsController(ClientCommandService commandService, ClientQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @PostMapping
    @Operation(summary = "Registrar cliente (HU-05)")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = {
                    @ExampleObject(name = "Registro exitoso",
                            value = "{\"nombre\": \"Estudio Luna\", \"empresa\": \"Estudio Luna SAC\", \"correo\": \"contacto@estudioluna.pe\", \"telefono\": \"987 654 321\", \"notas\": \"\"}"),
                    @ExampleObject(name = "Sin campos opcionales",
                            value = "{\"nombre\": \"Taller Quipu\", \"telefono\": \"945 111 222\"}"),
                    @ExampleObject(name = "ERROR 400: sin medio de contacto",
                            value = "{\"nombre\": \"Sin contacto\"}")
            }))
    public ResponseEntity<ClientResource> registerClient(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                                         @RequestBody RegisterClientResource resource) {
        var client = commandService.handle(RegisterClientCommandFromResourceAssembler.toCommandFromResource(userId, resource));
        return ResponseEntity.status(HttpStatus.CREATED).body(ClientResourceFromDomainAssembler.toResourceFromDomain(client));
    }

    @GetMapping
    @Operation(summary = "Consultar y buscar clientes (HU-06)", description = "Orden alfabético. q busca en nombre o empresa, sin mayúsculas ni tildes.")
    public List<ClientResource> getClients(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                           @Parameter(description = "Texto a buscar", example = "luna")
                                           @RequestParam(name = "q", required = false) String q) {
        return queryService.handle(new GetClientsQuery(userId, q)).stream()
                .map(ClientResourceFromDomainAssembler::toResourceFromDomain)
                .toList();
    }
}
