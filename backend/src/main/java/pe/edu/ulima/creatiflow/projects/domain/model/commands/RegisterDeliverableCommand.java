package pe.edu.ulima.creatiflow.projects.domain.model.commands;

import java.time.LocalDate;

/** Event Storming: comando "Registrar entregable" (HU-15). */
public record RegisterDeliverableCommand(Long projectId, Long freelancerId, String titulo, LocalDate fechaEntrega) {
}
