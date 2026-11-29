package pe.edu.ulima.creatiflow.shared.domain.validation;

import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Junta los errores de validación de varios campos para informarlos todos a la vez.
 * Uso: errors.add("nombre", "El nombre es obligatorio."); errors.throwIfAny("Revisa los datos.");
 */
public class FieldErrors {

    private final Map<String, String> errors = new LinkedHashMap<>();

    public void add(String field, String message) {
        errors.putIfAbsent(field, message);
    }

    public boolean has(String field) {
        return errors.containsKey(field);
    }

    public void throwIfAny(String message) {
        if (!errors.isEmpty()) {
            throw new InvalidFieldsException(message, errors);
        }
    }
}
