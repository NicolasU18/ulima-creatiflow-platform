package pe.edu.ulima.creatiflow.crm.infrastructure.persistence.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.ulima.creatiflow.crm.infrastructure.persistence.jpa.entities.ClientJpaEntity;

import java.util.List;
import java.util.Optional;

/** Repositorio de Spring Data sobre el modelo de persistencia. Solo lo usa el adaptador. */
public interface ClientJpaRepository extends JpaRepository<ClientJpaEntity, Long> {

    boolean existsByUsuarioIdAndCorreo(Long usuarioId, String correo);

    List<ClientJpaEntity> findAllByUsuarioId(Long usuarioId);

    Optional<ClientJpaEntity> findByIdAndUsuarioId(Long id, Long usuarioId);
}
