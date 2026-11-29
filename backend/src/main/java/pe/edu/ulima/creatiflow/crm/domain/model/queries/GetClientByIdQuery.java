package pe.edu.ulima.creatiflow.crm.domain.model.queries;

/** La usa la fachada ACL: otro contexto pregunta por un cliente, siempre dentro de la cartera del freelancer. */
public record GetClientByIdQuery(Long clientId, Long freelancerId) {
}
