package pe.edu.ulima.creatiflow.projects.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/** Fechas en formato AAAA-MM-DD. Las reglas (obligatorios, fin >= inicio) se revisan en el agregado Project. */
public record CreateProjectResource(
        @Schema(example = "Identidad visual") String nombre,
        @Schema(example = "1", description = "Id de un cliente de tu cartera") Long clienteId,
        @Schema(example = "Logotipo, paleta y manual de marca", description = "Opcional") String descripcion,
        @Schema(example = "2026-10-12") LocalDate fechaInicio,
        @Schema(example = "2026-10-30") LocalDate fechaFin) {
}
