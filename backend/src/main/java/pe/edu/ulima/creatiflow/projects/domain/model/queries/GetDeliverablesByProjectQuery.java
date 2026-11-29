package pe.edu.ulima.creatiflow.projects.domain.model.queries;

/** Entregables de un proyecto propio, ordenados por fecha de entrega. */
public record GetDeliverablesByProjectQuery(Long projectId, Long freelancerId) {
}
