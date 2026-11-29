package pe.edu.ulima.creatiflow.projects.domain.model.commands;

/** Event Storming: comando "Actualizar estado del proyecto" (HU-12, adelanto del Sprint 2). */
public record ChangeProjectStatusCommand(Long projectId, Long freelancerId, String estado) {
}
