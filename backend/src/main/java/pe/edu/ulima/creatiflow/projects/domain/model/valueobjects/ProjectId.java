package pe.edu.ulima.creatiflow.projects.domain.model.valueobjects;

/** Value Object: el proyecto al que pertenece un entregable (Regla 3: referencia por identidad). */
public record ProjectId(Long value) {

    public ProjectId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("El id del proyecto debe ser un número positivo");
        }
    }
}
