package pe.edu.ulima.creatiflow.iam.domain.model.valueobjects;

import pe.edu.ulima.creatiflow.shared.domain.validation.FieldErrors;
import pe.edu.ulima.creatiflow.shared.domain.validation.TextRules;

import java.util.Locale;

/**
 * Value Object: correo y contraseña escritos al iniciar sesión (HU-02).
 * Se valida a sí mismo: si falta un dato o el correo está mal escrito, no llega a buscarse el usuario.
 */
public record Credentials(String correo, String password) {

    public Credentials {
        correo = TextRules.clean(correo).toLowerCase(Locale.ROOT);
        password = password == null ? "" : password;
        var errors = new FieldErrors();
        if (correo.isEmpty()) {
            errors.add("correo", "El correo es obligatorio.");
        } else if (!TextRules.isValidEmail(correo)) {
            errors.add("correo", "El correo no tiene un formato válido.");
        }
        if (password.isBlank()) {
            errors.add("password", "La contraseña es obligatoria.");
        }
        errors.throwIfAny("Revisa los datos del formulario.");
    }
}
