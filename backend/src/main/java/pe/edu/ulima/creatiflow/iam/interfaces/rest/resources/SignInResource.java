package pe.edu.ulima.creatiflow.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record SignInResource(
        @Schema(example = "demo@creatiflow.pe") String correo,
        @Schema(example = "Clave2026") String password) {
}
