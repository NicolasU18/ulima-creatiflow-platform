package pe.edu.ulima.creatiflow.projects.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.ChangeProjectStatusCommand;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetProjectByIdQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetProjectsQuery;
import pe.edu.ulima.creatiflow.projects.domain.services.ProjectCommandService;
import pe.edu.ulima.creatiflow.projects.domain.services.ProjectQueryService;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.ChangeProjectStatusResource;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.CreateProjectResource;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.ProjectResource;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.transform.CreateProjectCommandFromResourceAssembler;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.transform.ProjectResourceFromViewAssembler;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceNotFoundException;
import pe.edu.ulima.creatiflow.shared.interfaces.rest.AuthenticatedRequest;

import java.util.List;

/** Open Host Service (REST) del contexto projects: los proyectos del freelancer de la sesión. */
@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects", description = "projects: crear (HU-09), listar y filtrar (HU-10), cambiar estado (HU-12)")
public class ProjectsController {

    private final ProjectCommandService commandService;
    private final ProjectQueryService queryService;

    public ProjectsController(ProjectCommandService commandService, ProjectQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @PostMapping
    @Operation(summary = "Crear proyecto (HU-09). Nace en PENDIENTE")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = {
                    @ExampleObject(name = "Creación exitosa",
                            value = "{\"nombre\": \"Identidad visual\", \"clienteId\": 1, \"descripcion\": \"Logotipo, paleta y manual de marca\", \"fechaInicio\": \"2026-10-12\", \"fechaFin\": \"2026-10-30\"}"),
                    @ExampleObject(name = "ERROR 400: fin antes del inicio",
                            value = "{\"nombre\": \"X\", \"clienteId\": 1, \"fechaInicio\": \"2026-10-12\", \"fechaFin\": \"2026-10-01\"}"),
                    @ExampleObject(name = "ERROR 404: cliente que no es tuyo",
                            value = "{\"nombre\": \"X\", \"clienteId\": 999, \"fechaInicio\": \"2026-10-12\", \"fechaFin\": \"2026-10-30\"}")
            }))
    public ResponseEntity<ProjectResource> createProject(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                                         @RequestBody CreateProjectResource resource) {
        var project = commandService.handle(CreateProjectCommandFromResourceAssembler.toCommandFromResource(userId, resource));
        return ResponseEntity.status(HttpStatus.CREATED).body(findOwnProject(project.getId(), userId));
    }

    @GetMapping
    @Operation(summary = "Listar proyectos y filtrar por estado (HU-10)", description = "Un estado fuera del catálogo responde 400.")
    public List<ProjectResource> getProjects(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                             @Parameter(description = "TODOS, PENDIENTE, EN_CURSO o FINALIZADO", example = "EN_CURSO")
                                             @RequestParam(name = "estado", required = false) String estado) {
        return queryService.handle(new GetProjectsQuery(userId, estado)).stream()
                .map(ProjectResourceFromViewAssembler::toResourceFromView)
                .toList();
    }

    @GetMapping("/{projectId}")
    @Operation(summary = "Detalle de un proyecto propio")
    public ProjectResource getProject(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                      @PathVariable Long projectId) {
        return findOwnProject(projectId, userId);
    }

    /** HU-12 (adelanto del Sprint 2): PENDIENTE -> EN_CURSO -> FINALIZADO, sin entregables pendientes para finalizar. */
    @PatchMapping("/{projectId}/status")
    @Operation(summary = "Actualizar estado del proyecto (HU-12, adelanto del Sprint 2)",
            description = "Solo avanza un paso. No se puede finalizar con entregables pendientes (409).")
    public ProjectResource changeStatus(@RequestAttribute(AuthenticatedRequest.USER_ID) Long userId,
                                        @PathVariable Long projectId,
                                        @RequestBody ChangeProjectStatusResource resource) {
        commandService.handle(new ChangeProjectStatusCommand(projectId, userId, resource.estado()));
        return findOwnProject(projectId, userId);
    }

    private ProjectResource findOwnProject(Long projectId, Long userId) {
        return queryService.handle(new GetProjectByIdQuery(projectId, userId))
                .map(ProjectResourceFromViewAssembler::toResourceFromView)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado."));
    }
}
