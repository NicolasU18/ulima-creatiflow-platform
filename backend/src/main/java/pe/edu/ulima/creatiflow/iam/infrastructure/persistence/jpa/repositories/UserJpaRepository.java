package pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.entities.UserJpaEntity;

import java.util.Optional;

/** Repositorio de Spring Data sobre el modelo de persistencia. Solo lo usa el adaptador. */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

    boolean existsByCorreo(String correo);

    Optional<UserJpaEntity> findByCorreo(String correo);
}
