package pe.edu.ulima.creatiflow.projects.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetDeliverablesByProjectQuery;
import pe.edu.ulima.creatiflow.projects.domain.services.DeliverableCommandService;
import pe.edu.ulima.creatiflow.projects.domain.services.DeliverableQueryService;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.DeliverableResource;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.RegisterDeliverableResource;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.transform.DeliverableResourceFromDomainAssembler;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.transform.RegisterDeliverableCommandFromResourceAssembler;
import pe.edu.ulima.creatiflow.shared.interfaces.rest.AuthenticatedRequest;

import java.util.List;

/** Entregables dentro de un proyecto propio (HU-15). */
@RestController
@RequestMapping("/api/v1/projects/{projectId}/deliverables")
@Tag(name = "Project deliverables", description = "projects: registrar entregables de un proyecto (HU-15)")
public class ProjectDeliverablesController {

    private final DeliverableCommandService commandService;
    private final DeliverableQueryService queryService;

    public ProjectDeliverablesController(DeliverableCommandService commandService, DeliverableQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @PostMapping
    @Operation(summary = "Registrar entregable (HU-15). Nace en PENDIENTE")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = {
                    @ExampleObject(name = "Registro exitoso", value = "{\"titulo\": \"Manual de marca\", \"fechaEntrega\": \"2026-10-30\"}"),
                    @ExampleObject(name = "ERROR 400: antes del inicio del proyecto",
                            value = "{\"titulo\": \"Manual de marca\", \"fechaEntrega\": \"2026-10-01\"}")
            }))
    public ResponseEntity<DeliverableResource> registerDeliverable(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                                                   @PathVariable Long projectId,
                                                                   @RequestBody RegisterDeliverableResource resource) {
        var deliverable = commandService.handle(
                RegisterDeliverableCommandFromResourceAssembler.toCommandFromResource(projectId, userId, resource));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DeliverableResourceFromDomainAssembler.toResourceFromDomain(deliverable));
    }

    @GetMapping
    @Operation(summary = "Entregables del proyecto, ordenados por fecha de entrega")
    public List<DeliverableResource> getDeliverables(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                                     @PathVariable Long projectId) {
        return queryService.handle(new GetDeliverablesByProjectQuery(projectId, userId)).stream()
                .map(DeliverableResourceFromDomainAssembler::toResourceFromDomain)
                .toList();
    }
}
