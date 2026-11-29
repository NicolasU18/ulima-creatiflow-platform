package pe.edu.ulima.creatiflow.projects.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record RegisterDeliverableResource(
        @Schema(example = "Manual de marca") String titulo,
        @Schema(example = "2026-10-30") LocalDate fechaEntrega) {
}
