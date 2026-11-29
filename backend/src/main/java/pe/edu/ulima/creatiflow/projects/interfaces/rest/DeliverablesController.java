package pe.edu.ulima.creatiflow.projects.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetPendingDeliverablesQuery;
import pe.edu.ulima.creatiflow.projects.domain.services.DeliverableQueryService;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.PendingDeliverableResource;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.transform.PendingDeliverableResourceFromViewAssembler;
import pe.edu.ulima.creatiflow.shared.interfaces.rest.AuthenticatedRequest;

import java.util.List;

/** Vista de todos los entregables pendientes del freelancer (HU-17). */
@RestController
@RequestMapping("/api/v1/deliverables")
@Tag(name = "Deliverables", description = "projects: entregables pendientes (HU-17)")
public class DeliverablesController {

    private final DeliverableQueryService queryService;

    public DeliverablesController(DeliverableQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/pending")
    @Operation(summary = "Consultar entregables pendientes (HU-17)", description = "Solo pendientes, de tus proyectos, ordenados por fecha.")
    public List<PendingDeliverableResource> getPending(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId) {
        return queryService.handle(new GetPendingDeliverablesQuery(userId)).stream()
                .map(PendingDeliverableResourceFromViewAssembler::toResourceFromView)
                .toList();
    }
}
