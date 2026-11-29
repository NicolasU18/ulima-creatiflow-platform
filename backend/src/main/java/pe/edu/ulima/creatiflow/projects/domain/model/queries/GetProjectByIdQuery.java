package pe.edu.ulima.creatiflow.projects.domain.model.queries;

/** Un proyecto, siempre dentro de los del freelancer (si es ajeno, no existe para él). */
public record GetProjectByIdQuery(Long projectId, Long freelancerId) {
}
