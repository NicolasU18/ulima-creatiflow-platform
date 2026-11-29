package pe.edu.ulima.creatiflow.projects.interfaces.rest.resources;

import java.time.LocalDate;

public record ProjectResource(
        Long id,
        String nombre,
        Long clienteId,
        String clienteNombre,
        String descripcion,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String estado) {
}
