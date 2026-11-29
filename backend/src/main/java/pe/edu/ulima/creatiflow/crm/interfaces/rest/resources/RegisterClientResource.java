package pe.edu.ulima.creatiflow.crm.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/** Las reglas (nombre obligatorio, al menos un medio de contacto) se revisan en el agregado Client. */
public record RegisterClientResource(
        @Schema(example = "Estudio Luna") String nombre,
        @Schema(example = "Estudio Luna SAC", description = "Opcional") String empresa,
        @Schema(example = "contacto@estudioluna.pe") String correo,
        @Schema(example = "987 654 321") String telefono,
        @Schema(example = "Preferencia de contacto por correo", description = "Opcional") String notas) {
}
