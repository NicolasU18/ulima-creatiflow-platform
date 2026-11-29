package pe.edu.ulima.creatiflow.projects.domain.model.valueobjects;

/**
 * Value Object: el cliente del proyecto (vive en el contexto crm).
 * Regla 3 de agregados: Project guarda un ClientId, nunca un objeto Client.
 */
public record ClientId(Long value) {

    public ClientId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("El id del cliente debe ser un número positivo");
        }
    }
}
