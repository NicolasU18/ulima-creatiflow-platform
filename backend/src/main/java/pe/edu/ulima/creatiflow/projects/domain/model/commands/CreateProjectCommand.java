package pe.edu.ulima.creatiflow.projects.domain.model.commands;

import java.time.LocalDate;

/** Event Storming: comando "Crear proyecto" (HU-09). */
public record CreateProjectCommand(Long freelancerId, Long clienteId, String nombre, String descripcion,
                                   LocalDate fechaInicio, LocalDate fechaFin) {
}
