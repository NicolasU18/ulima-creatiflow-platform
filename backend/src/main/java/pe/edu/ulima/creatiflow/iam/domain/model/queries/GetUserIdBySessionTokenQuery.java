package pe.edu.ulima.creatiflow.iam.domain.model.queries;

/** La usa el interceptor de autorización: ¿a qué usuario pertenece este token, si sigue vigente? */
public record GetUserIdBySessionTokenQuery(String token) {
}
