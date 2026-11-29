package pe.edu.ulima.creatiflow.crm.domain.model.valueobjects;

/**
 * Value Object: el freelancer dueño de la cartera.
 * Regla 3 de agregados (referencia por identidad): crm no conoce la clase User de iam, solo su id.
 */
public record FreelancerId(Long value) {

    public FreelancerId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("El id del freelancer debe ser un número positivo");
        }
    }
}
