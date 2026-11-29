package pe.edu.ulima.creatiflow.crm.domain.model.queries;

/** Event Storming: vista "Cartera de clientes" (HU-06). texto vacío = todos. */
public record GetClientsQuery(Long freelancerId, String texto) {
}
