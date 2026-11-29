package pe.edu.ulima.creatiflow.shared.domain.exceptions;

import java.util.Map;

/**
 * Una o más invariantes de un agregado no se cumplen. Lleva un mensaje por campo
 * para que el formulario pueda mostrar cada error junto a su campo. Se traduce a HTTP 400.
 */
public class InvalidFieldsException extends IllegalArgumentException {

    private final Map<String, String> errors;

    public InvalidFieldsException(String message, Map<String, String> errors) {
        super(message);
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
