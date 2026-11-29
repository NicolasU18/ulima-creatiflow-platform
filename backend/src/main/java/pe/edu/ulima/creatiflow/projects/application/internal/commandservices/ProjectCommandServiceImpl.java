package pe.edu.ulima.creatiflow.projects.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.projects.application.internal.outboundservices.acl.ExternalCrmService;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.ChangeProjectStatusCommand;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.CreateProjectCommand;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatus;
import pe.edu.ulima.creatiflow.projects.domain.repositories.DeliverableRepository;
import pe.edu.ulima.creatiflow.projects.domain.repositories.ProjectRepository;
import pe.edu.ulima.creatiflow.projects.domain.services.ProjectCommandService;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceNotFoundException;

/**
 * Servicio de aplicación de proyectos: orquesta, no decide. Las reglas viven en el agregado Project.
 * Lo que necesita a OTRO agregado o contexto (¿el cliente es mío?, ¿cuántos entregables pendientes hay?)
 * se resuelve aquí y se le pasa al agregado.
 */
@Service
@Transactional
public class ProjectCommandServiceImpl implements ProjectCommandService {

    private final ProjectRepository projectRepository;
    private final DeliverableRepository deliverableRepository;
    private final ExternalCrmService externalCrmService;

    public ProjectCommandServiceImpl(ProjectRepository projectRepository, DeliverableRepository deliverableRepository,
                                     ExternalCrmService externalCrmService) {
        this.projectRepository = projectRepository;
        this.deliverableRepository = deliverableRepository;
        this.externalCrmService = externalCrmService;
    }

    /** HU-09: el agregado valida los datos; aquí se comprueba que el cliente sea de la cartera del freelancer. */
    @Override
    public Project handle(CreateProjectCommand command) {
        var project = Project.create(new FreelancerId(command.freelancerId()), command.clienteId(), command.nombre(),
                command.descripcion(), command.fechaInicio(), command.fechaFin());
        // Cliente ajeno o inexistente: el mismo 404, sin revelar nada del cliente de otro freelancer (esc. 5).
        if (externalCrmService.fetchClientNameOwnedBy(project.getClientId(), project.getFreelancerId()).isEmpty()) {
            throw new ResourceNotFoundException("clienteId", "El cliente seleccionado no existe en tu cartera.");
        }
        return projectRepository.save(project);
    }

    /** HU-12 (adelanto del Sprint 2). Orden: 404 si no es suyo, 400 si el estado no existe, 409 si la regla no lo permite. */
    @Override
    public Project handle(ChangeProjectStatusCommand command) {
        var project = projectRepository.findByIdAndFreelancerId(command.projectId(), new FreelancerId(command.freelancerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado."));
        var nuevoEstado = ProjectStatus.fromCatalog(command.estado());
        var pendientes = deliverableRepository.countPendingByProjectId(new ProjectId(project.getId()));
        project.changeStatus(nuevoEstado, pendientes);
        return projectRepository.save(project);
    }
}
