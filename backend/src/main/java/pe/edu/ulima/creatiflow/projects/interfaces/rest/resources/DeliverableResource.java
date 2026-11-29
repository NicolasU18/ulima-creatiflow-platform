package pe.edu.ulima.creatiflow.projects.interfaces.rest.resources;

import java.time.LocalDate;

public record DeliverableResource(
        Long id,
        Long proyectoId,
        String titulo,
        LocalDate fechaEntrega,
        String estado,
        LocalDate fechaMarcado) {
}
