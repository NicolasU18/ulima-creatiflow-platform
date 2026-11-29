package pe.edu.ulima.creatiflow.crm.domain.model.aggregates;

import pe.edu.ulima.creatiflow.crm.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.shared.domain.validation.FieldErrors;
import pe.edu.ulima.creatiflow.shared.domain.validation.TextRules;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Agregado "Cliente" de la cartera de un freelancer (HU-05 y HU-06).
 *
 * Regla 1 de agregados (invariantes verdaderas): un cliente siempre tiene nombre y al menos un
 * medio de contacto (correo o teléfono), y esos datos tienen un formato válido.
 * Regla 3 (referencia por identidad): el dueño es un FreelancerId, no un objeto User.
 */
public class Client {

    private static final Pattern PHONE = Pattern.compile("^\\+?[\\d\\s-]{6,20}$");

    private final Long id;
    private final FreelancerId freelancerId;
    private final String nombre;
    private final String empresa;
    private final String correo;
    private final String telefono;
    private final String notas;

    private Client(Long id, FreelancerId freelancerId, String nombre, String empresa,
                   String correo, String telefono, String notas) {
        this.id = id;
        this.freelancerId = freelancerId;
        this.nombre = nombre;
        this.empresa = empresa;
        this.correo = correo;
        this.telefono = telefono;
        this.notas = notas;
    }

    /** Event Storming: comando "Registrar cliente". Empresa y notas son opcionales (HU-05 esc. 5). */
    public static Client register(FreelancerId freelancerId, String nombre, String empresa,
                                  String correo, String telefono, String notas) {
        if (freelancerId == null) {
            throw new IllegalArgumentException("El cliente debe pertenecer a un freelancer");
        }
        var cleanName = TextRules.clean(nombre);
        var cleanCompany = TextRules.clean(empresa);
        var cleanEmail = TextRules.clean(correo).toLowerCase(Locale.ROOT);
        var cleanPhone = TextRules.clean(telefono);
        var cleanNotes = TextRules.clean(notas);
        var errors = new FieldErrors();

        if (cleanName.isEmpty()) {
            errors.add("nombre", "El nombre es obligatorio.");
        } else if (cleanName.length() > 150) {
            errors.add("nombre", "El nombre no puede superar 150 caracteres.");
        }
        if (cleanEmail.isEmpty() && cleanPhone.isEmpty()) {
            errors.add("contacto", "Debe ingresar al menos un medio de contacto (correo o teléfono).");
        }
        if (!cleanEmail.isEmpty() && !TextRules.isValidEmail(cleanEmail)) {
            errors.add("correo", "El correo no tiene un formato válido.");
        }
        if (!cleanPhone.isEmpty() && !PHONE.matcher(cleanPhone).matches()) {
            errors.add("telefono", "El teléfono solo puede contener números, espacios o guiones (6 a 20 caracteres).");
        }
        if (cleanCompany.length() > 150) {
            errors.add("empresa", "La empresa no puede superar 150 caracteres.");
        }
        if (cleanNotes.length() > 500) {
            errors.add("notas", "Las notas no pueden superar 500 caracteres.");
        }
        errors.throwIfAny("Revisa los datos del cliente.");

        return new Client(null, freelancerId, cleanName, cleanCompany, cleanEmail, cleanPhone, cleanNotes);
    }

    /** Reconstruye un cliente que ya existe (lo usa el adaptador del repositorio). */
    public static Client restore(Long id, FreelancerId freelancerId, String nombre, String empresa,
                                 String correo, String telefono, String notas) {
        return new Client(id, freelancerId, nombre, empresa, correo, telefono, notas);
    }

    public boolean hasCorreo() {
        return !correo.isEmpty();
    }

    /** HU-06: coincide si el nombre o la empresa contienen el texto, sin importar mayúsculas ni tildes. */
    public boolean matchesSearch(String text) {
        var wanted = TextRules.normalize(text);
        return wanted.isEmpty()
                || TextRules.normalize(nombre).contains(wanted)
                || TextRules.normalize(empresa).contains(wanted);
    }

    public Long getId() {
        return id;
    }

    public FreelancerId getFreelancerId() {
        return freelancerId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmpresa() {
        return empresa;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getNotas() {
        return notas;
    }
}
