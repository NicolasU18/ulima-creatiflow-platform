package pe.edu.ulima.creatiflow.iam.interfaces.rest.resources;

/** Nunca incluye la contraseña ni su hash (HU-01 esc. 6). */
public record UserResource(Long id, String nombre, String correo) {
}
