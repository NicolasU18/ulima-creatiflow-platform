package pe.edu.ulima.creatiflow.shared.application.exceptions;

/**
 * Lo lanzan los servicios de aplicación cuando un agregado no existe o no pertenece al usuario.
 * Se traduce a HTTP 404. Si se indica un campo, el error se muestra junto a ese campo del formulario.
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String field;

    public ResourceNotFoundException(String message) {
        this(null, message);
    }

    public ResourceNotFoundException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
