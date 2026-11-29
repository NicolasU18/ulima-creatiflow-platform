package pe.edu.ulima.creatiflow.projects.domain.model.valueobjects;

/** Value Object: el freelancer dueño del proyecto (id de un usuario de iam; projects no conoce la clase User). */
public record FreelancerId(Long value) {

    public FreelancerId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("El id del freelancer debe ser un número positivo");
        }
    }
}
