package pe.edu.ulima.creatiflow.projects.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.projects.application.internal.outboundservices.acl.ExternalCrmService;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetDeliverablesByProjectQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetPendingDeliverablesQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.readmodels.PendingDeliverableView;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectId;
import pe.edu.ulima.creatiflow.projects.domain.repositories.DeliverableRepository;
import pe.edu.ulima.creatiflow.projects.domain.repositories.ProjectRepository;
import pe.edu.ulima.creatiflow.projects.domain.services.DeliverableQueryService;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceNotFoundException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeliverableQueryServiceImpl implements DeliverableQueryService {

    private static final Comparator<Deliverable> BY_DATE =
            Comparator.comparing(Deliverable::getFechaEntrega).thenComparing(Deliverable::getId);

    private final ProjectRepository projectRepository;
    private final DeliverableRepository deliverableRepository;
    private final ExternalCrmService externalCrmService;

    public DeliverableQueryServiceImpl(ProjectRepository projectRepository, DeliverableRepository deliverableRepository,
                                       ExternalCrmService externalCrmService) {
        this.projectRepository = projectRepository;
        this.deliverableRepository = deliverableRepository;
        this.externalCrmService = externalCrmService;
    }

    /** Entregables de un proyecto propio, por fecha de entrega. Proyecto ajeno o inexistente: 404. */
    @Override
    public List<Deliverable> handle(GetDeliverablesByProjectQuery query) {
        var project = projectRepository.findByIdAndFreelancerId(query.projectId(), new FreelancerId(query.freelancerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado."));
        return deliverableRepository.findAllByProjectId(new ProjectId(project.getId())).stream()
                .sorted(BY_DATE)
                .toList();
    }

    /**
     * HU-17: solo PENDIENTES (esc. 4), solo de proyectos del freelancer (esc. 3),
     * ordenados por fecha (esc. 1) y con el nombre del proyecto y del cliente.
     */
    @Override
    public List<PendingDeliverableView> handle(GetPendingDeliverablesQuery query) {
        Map<Long, Project> ownProjects = projectRepository.findAllByFreelancerId(new FreelancerId(query.freelancerId()))
                .stream()
                .collect(Collectors.toMap(Project::getId, Function.identity()));
        if (ownProjects.isEmpty()) {
            return List.of();
        }
        return deliverableRepository.findAllPendingByProjectIds(ownProjects.keySet()).stream()
                .sorted(BY_DATE)
                .map(deliverable -> {
                    var project = ownProjects.get(deliverable.getProjectId().value());
                    var clientName = externalCrmService
                            .fetchClientNameOwnedBy(project.getClientId(), project.getFreelancerId())
                            .orElse("");
                    return new PendingDeliverableView(deliverable, project.getNombre(), clientName);
                })
                .toList();
    }
}
