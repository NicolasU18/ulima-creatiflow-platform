package pe.edu.ulima.creatiflow.crm.interfaces.rest.resources;

/** No incluye el dueño: el cliente siempre es del usuario de la sesión. */
public record ClientResource(Long id, String nombre, String empresa, String correo, String telefono, String notas) {
}
