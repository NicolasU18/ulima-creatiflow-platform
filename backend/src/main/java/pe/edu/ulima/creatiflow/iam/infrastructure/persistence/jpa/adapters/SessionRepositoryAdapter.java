package pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.adapters;

import org.springframework.stereotype.Repository;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.Session;
import pe.edu.ulima.creatiflow.iam.domain.repositories.SessionRepository;
import pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.entities.SessionJpaEntity;
import pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.repositories.SessionJpaRepository;

import java.time.Instant;
import java.util.Optional;

/** ADAPTADOR del repositorio de sesiones (dominio Session <-> persistencia SessionJpaEntity). */
@Repository
public class SessionRepositoryAdapter implements SessionRepository {

    private final SessionJpaRepository jpaRepository;

    public SessionRepositoryAdapter(SessionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Session save(Session session) {
        var entity = session.getId() == null
                ? new SessionJpaEntity()
                : jpaRepository.findById(session.getId()).orElseThrow();
        entity.setToken(session.getToken());
        entity.setUsuarioId(session.getUserId());
        entity.setExpiraEn(session.getExpiresAt());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Session> findByToken(String token) {
        return jpaRepository.findByToken(token).map(this::toDomain);
    }

    @Override
    public void deleteByToken(String token) {
        jpaRepository.deleteByToken(token);
    }

    @Override
    public void deleteExpiredAt(Instant now) {
        jpaRepository.deleteExpiredAt(now);
    }

    private Session toDomain(SessionJpaEntity entity) {
        return Session.restore(entity.getId(), entity.getToken(), entity.getUsuarioId(), entity.getExpiraEn());
    }
}
