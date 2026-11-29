package pe.edu.ulima.creatiflow.projects.interfaces.rest.resources;

import java.time.LocalDate;

/** HU-17: título, proyecto, cliente y fecha. */
public record PendingDeliverableResource(
        Long id,
        Long proyectoId,
        String titulo,
        LocalDate fechaEntrega,
        String estado,
        LocalDate fechaMarcado,
        String proyectoNombre,
        String clienteNombre) {
}
