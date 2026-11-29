package pe.edu.ulima.creatiflow.projects.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.projects.application.internal.outboundservices.acl.ExternalCrmService;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetProjectByIdQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetProjectsQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.readmodels.ProjectView;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatusFilter;
import pe.edu.ulima.creatiflow.projects.domain.repositories.ProjectRepository;
import pe.edu.ulima.creatiflow.projects.domain.services.ProjectQueryService;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProjectQueryServiceImpl implements ProjectQueryService {

    private final ProjectRepository projectRepository;
    private final ExternalCrmService externalCrmService;

    public ProjectQueryServiceImpl(ProjectRepository projectRepository, ExternalCrmService externalCrmService) {
        this.projectRepository = projectRepository;
        this.externalCrmService = externalCrmService;
    }

    @Override
    public Optional<ProjectView> handle(GetProjectByIdQuery query) {
        return projectRepository.findByIdAndFreelancerId(query.projectId(), new FreelancerId(query.freelancerId()))
                .map(this::toView);
    }

    /** HU-10: solo los proyectos del freelancer (esc. 4), filtrados por estado y ordenados por fecha de fin. */
    @Override
    public List<ProjectView> handle(GetProjectsQuery query) {
        var filter = new ProjectStatusFilter(query.estado());
        return projectRepository.findAllByFreelancerId(new FreelancerId(query.freelancerId())).stream()
                .filter(project -> filter.accepts(project.getEstado()))
                .sorted(Comparator.comparing(Project::getFechaFin).thenComparing(Project::getId))
                .map(this::toView)
                .toList();
    }

    private ProjectView toView(Project project) {
        var clientName = externalCrmService.fetchClientNameOwnedBy(project.getClientId(), project.getFreelancerId())
                .orElse("");
        return new ProjectView(project, clientName);
    }
}
