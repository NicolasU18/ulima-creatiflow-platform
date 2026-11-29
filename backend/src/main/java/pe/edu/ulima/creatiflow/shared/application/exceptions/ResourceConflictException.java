package pe.edu.ulima.creatiflow.shared.application.exceptions;

/**
 * Lo lanzan los servicios de aplicación cuando un dato ya existe (por ejemplo, un correo repetido).
 * Se traduce a HTTP 409 e indica qué campo provocó el conflicto.
 */
public class ResourceConflictException extends RuntimeException {

    private final String field;

    public ResourceConflictException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
