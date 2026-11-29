package pe.edu.ulima.creatiflow.projects.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ChangeProjectStatusResource(
        @Schema(example = "EN_CURSO", description = "PENDIENTE, EN_CURSO o FINALIZADO") String estado) {
}
