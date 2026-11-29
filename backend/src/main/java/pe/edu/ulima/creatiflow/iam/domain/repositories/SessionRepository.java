package pe.edu.ulima.creatiflow.iam.domain.repositories;

import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.Session;

import java.time.Instant;
import java.util.Optional;

/** PUERTO del repositorio de sesiones. */
public interface SessionRepository {

    Session save(Session session);

    Optional<Session> findByToken(String token);

    void deleteByToken(String token);

    void deleteExpiredAt(Instant now);
}
