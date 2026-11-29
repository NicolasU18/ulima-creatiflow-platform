package pe.edu.ulima.creatiflow.iam.domain.model.valueobjects;

import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.Session;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;

/** Resultado de iniciar sesión: el usuario y la sesión (con su token) que se acaba de abrir. */
public record AuthenticatedSession(User user, Session session) {
}
