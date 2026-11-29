package pe.edu.ulima.creatiflow.projects.domain.model.valueobjects;

import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.util.Map;

/** Ciclo de vida de un proyecto: nace PENDIENTE (HU-09), luego EN_CURSO y por último FINALIZADO. */
public enum ProjectStatus {
    PENDIENTE("Pendiente"),
    EN_CURSO("En curso"),
    FINALIZADO("Finalizado");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    /** Nombre legible para los mensajes ("En curso"). */
    public String label() {
        return label;
    }

    /** HU-12: el estado solo avanza un paso. FINALIZADO no tiene siguiente. */
    public ProjectStatus next() {
        return switch (this) {
            case PENDIENTE -> EN_CURSO;
            case EN_CURSO -> FINALIZADO;
            case FINALIZADO -> null;
        };
    }

    /** HU-12 esc. 4: solo se aceptan los estados del catálogo. */
    public static ProjectStatus fromCatalog(String value) {
        for (var status : values()) {
            if (status.name().equals(value)) {
                return status;
            }
        }
        var message = "El estado debe ser Pendiente, En curso o Finalizado.";
        throw new InvalidFieldsException(message, Map.of("estado", message));
    }
}
