package pe.edu.ulima.creatiflow.projects.domain.model.queries;

/** Event Storming: vista "Mis proyectos" (HU-10). estado: TODOS, PENDIENTE, EN_CURSO o FINALIZADO. */
public record GetProjectsQuery(Long freelancerId, String estado) {
}
