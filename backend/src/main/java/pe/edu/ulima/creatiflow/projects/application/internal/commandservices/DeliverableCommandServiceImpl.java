package pe.edu.ulima.creatiflow.projects.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.domain.model.commands.RegisterDeliverableCommand;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.repositories.DeliverableRepository;
import pe.edu.ulima.creatiflow.projects.domain.repositories.ProjectRepository;
import pe.edu.ulima.creatiflow.projects.domain.services.DeliverableCommandService;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceNotFoundException;

/** HU-15: carga el proyecto PROPIO, le pide que cree el entregable (el proyecto valida la fecha) y lo guarda. */
@Service
@Transactional
public class DeliverableCommandServiceImpl implements DeliverableCommandService {

    private final ProjectRepository projectRepository;
    private final DeliverableRepository deliverableRepository;

    public DeliverableCommandServiceImpl(ProjectRepository projectRepository, DeliverableRepository deliverableRepository) {
        this.projectRepository = projectRepository;
        this.deliverableRepository = deliverableRepository;
    }

    @Override
    public Deliverable handle(RegisterDeliverableCommand command) {
        var project = projectRepository.findByIdAndFreelancerId(command.projectId(), new FreelancerId(command.freelancerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto no encontrado."));
        var deliverable = project.registerDeliverable(command.titulo(), command.fechaEntrega());
        return deliverableRepository.save(deliverable);
    }
}
