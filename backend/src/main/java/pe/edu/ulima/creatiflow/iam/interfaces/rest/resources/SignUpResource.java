package pe.edu.ulima.creatiflow.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/** Las reglas (obligatorios, formato, política de contraseña) NO se revisan aquí sino en el agregado User. */
public record SignUpResource(
        @Schema(example = "Ana Torres") String nombre,
        @Schema(example = "ana@correo.com") String correo,
        @Schema(example = "Clave2026") String password) {
}
