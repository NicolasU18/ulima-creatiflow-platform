package pe.edu.ulima.creatiflow.shared.domain.validation;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Reglas técnicas sobre textos, sin palabras de negocio (igual que en el frontend: shared/utils/validation.js). */
public final class TextRules {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    private TextRules() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** Quita espacios al inicio y al final; null se vuelve texto vacío. */
    public static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isValidEmail(String value) {
        return value != null && EMAIL.matcher(value.trim()).matches();
    }

    /** Para búsquedas: sin mayúsculas ni tildes ("Café" -> "cafe"). */
    public static String normalize(String value) {
        var withoutAccents = Normalizer.normalize(clean(value), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return withoutAccents.toLowerCase(Locale.ROOT);
    }
}
