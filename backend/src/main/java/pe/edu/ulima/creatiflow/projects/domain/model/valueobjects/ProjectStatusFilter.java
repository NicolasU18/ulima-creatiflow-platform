package pe.edu.ulima.creatiflow.projects.domain.model.valueobjects;

/**
 * Value Object: el filtro de la lista de proyectos (HU-10). TODOS o uno de los estados del catálogo.
 * Un valor fuera del catálogo no se acepta (HU-10 esc. 6): la API responde 400 y el frontend
 * conserva el último filtro válido.
 */
public record ProjectStatusFilter(String value) {

    public static final String ALL = "TODOS";

    public ProjectStatusFilter {
        value = value == null || value.isBlank() ? ALL : value.trim();
        if (!ALL.equals(value) && !isStatus(value)) {
            throw new IllegalArgumentException("El estado indicado no es válido.");
        }
    }

    public boolean accepts(ProjectStatus status) {
        return ALL.equals(value) || status.name().equals(value);
    }

    private static boolean isStatus(String value) {
        for (var status : ProjectStatus.values()) {
            if (status.name().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
