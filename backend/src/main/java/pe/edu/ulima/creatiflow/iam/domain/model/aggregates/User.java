package pe.edu.ulima.creatiflow.iam.domain.model.aggregates;

import pe.edu.ulima.creatiflow.iam.domain.services.PasswordHasher;
import pe.edu.ulima.creatiflow.shared.domain.validation.FieldErrors;
import pe.edu.ulima.creatiflow.shared.domain.validation.TextRules;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Agregado "Usuario" (el freelancer dueño de la cuenta). HU-01.
 *
 * Regla 1 de agregados (invariantes verdaderas): no puede existir un User con nombre vacío,
 * correo mal escrito o una contraseña que no cumpla la política. Por eso se valida aquí y no en el controlador.
 * La contraseña nunca se guarda: solo su hash (HU-01 esc. 6).
 */
public class User {

    private static final int MAX_NAME_LENGTH = 100;
    private static final Pattern HAS_LETTER = Pattern.compile("[A-Za-zÁÉÍÓÚáéíóúÑñ]");
    private static final Pattern HAS_DIGIT = Pattern.compile("\\d");

    private final Long id;
    private final String nombre;
    private final String correo;
    private final String passwordHash;

    private User(Long id, String nombre, String correo, String passwordHash) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
    }

    /** Event Storming: comando "Registrar usuario". Valida todo y guarda solo el hash de la contraseña. */
    public static User register(String nombre, String correo, String password, PasswordHasher hasher) {
        var cleanName = TextRules.clean(nombre);
        var cleanEmail = TextRules.clean(correo).toLowerCase(Locale.ROOT);
        var errors = new FieldErrors();

        if (cleanName.isEmpty()) {
            errors.add("nombre", "El nombre es obligatorio.");
        } else if (cleanName.length() > MAX_NAME_LENGTH) {
            errors.add("nombre", "El nombre no puede superar 100 caracteres.");
        }
        if (cleanEmail.isEmpty()) {
            errors.add("correo", "El correo es obligatorio.");
        } else if (!TextRules.isValidEmail(cleanEmail)) {
            errors.add("correo", "El correo no tiene un formato válido.");
        }
        var passwordProblem = passwordPolicyViolation(password);
        if (passwordProblem != null) {
            errors.add("password", passwordProblem);
        }
        errors.throwIfAny("Revisa los datos del formulario.");

        return new User(null, cleanName, cleanEmail, hasher.hash(password));
    }

    /** Reconstruye un usuario que ya existe (lo usa el adaptador del repositorio). */
    public static User restore(Long id, String nombre, String correo, String passwordHash) {
        return new User(id, nombre, correo, passwordHash);
    }

    /** Política de contraseñas: mínimo 8 caracteres, con letras y números (HU-01 esc. 3, 5 y 7). */
    static String passwordPolicyViolation(String password) {
        var value = password == null ? "" : password;
        if (value.isEmpty()) {
            return "La contraseña es obligatoria.";
        }
        if (value.length() < 8) {
            return "La contraseña debe tener al menos 8 caracteres.";
        }
        if (!HAS_LETTER.matcher(value).find()) {
            return "La contraseña debe incluir letras.";
        }
        if (!HAS_DIGIT.matcher(value).find()) {
            return "La contraseña debe incluir números.";
        }
        return null;
    }

    /** HU-02: compara la contraseña escrita con el hash guardado, sin descifrar nada. */
    public boolean passwordMatches(String password, PasswordHasher hasher) {
        return hasher.matches(password, passwordHash);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
