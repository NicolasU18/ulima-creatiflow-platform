package pe.edu.ulima.creatiflow.shared.interfaces.rest;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceConflictException;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceNotFoundException;
import pe.edu.ulima.creatiflow.shared.application.exceptions.UnauthorizedException;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.util.Map;

/**
 * Traduce las excepciones a respuestas HTTP con formato ProblemDetail (RFC 9457).
 * Así una invariante violada dentro de un agregado llega al cliente de la API.
 * La propiedad extra "errors" lleva el mensaje de cada campo (el frontend lo muestra junto al campo).
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /** Invariantes con mensaje por campo (por ejemplo, "El nombre es obligatorio."). */
    @ExceptionHandler(InvalidFieldsException.class)
    public ProblemDetail handleInvalidFields(InvalidFieldsException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setProperty("errors", ex.getErrors());
        return problem;
    }

    /** Invariante violada sin campo concreto (por ejemplo, un filtro de estado no válido). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleInvalidArgument(IllegalArgumentException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** Operación no permitida en el estado actual (por ejemplo, retroceder el estado de un proyecto). */
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleInvalidState(IllegalStateException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** Dato repetido (por ejemplo, un correo ya registrado). */
    @ExceptionHandler(ResourceConflictException.class)
    public ProblemDetail handleConflict(ResourceConflictException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setProperty("errors", Map.of(ex.getField(), ex.getMessage()));
        return problem;
    }

    /** No existe o es de otro usuario: en ambos casos 404, para no revelar datos ajenos. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        if (ex.getField() != null) {
            problem.setProperty("errors", Map.of(ex.getField(), ex.getMessage()));
        }
        return problem;
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    /** JSON mal formado o con tipos incorrectos (por ejemplo, texto donde va un número). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no tiene un formato válido.");
    }

    /** Parámetro de la ruta con tipo incorrecto (por ejemplo, /projects/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "El parámetro %s no tiene un formato válido.".formatted(ex.getName()));
    }
}
