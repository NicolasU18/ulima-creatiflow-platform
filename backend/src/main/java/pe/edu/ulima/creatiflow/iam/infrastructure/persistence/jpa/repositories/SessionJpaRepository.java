package pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.entities.SessionJpaEntity;

import java.time.Instant;
import java.util.Optional;

/** Repositorio de Spring Data sobre el modelo de persistencia. Solo lo usa el adaptador. */
public interface SessionJpaRepository extends JpaRepository<SessionJpaEntity, Long> {

    Optional<SessionJpaEntity> findByToken(String token);

    @Modifying
    @Query("delete from SessionJpaEntity s where s.token = :token")
    void deleteByToken(String token);

    @Modifying
    @Query("delete from SessionJpaEntity s where s.expiraEn <= :now")
    void deleteExpiredAt(Instant now);
}
