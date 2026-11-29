package pe.edu.ulima.creatiflow.shared.application.exceptions;

/** No hay una sesión válida o las credenciales no coinciden. Se traduce a HTTP 401. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
