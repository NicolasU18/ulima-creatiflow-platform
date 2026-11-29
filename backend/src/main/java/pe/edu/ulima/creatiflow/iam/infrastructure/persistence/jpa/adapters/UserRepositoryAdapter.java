package pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.adapters;

import org.springframework.stereotype.Repository;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.domain.repositories.UserRepository;
import pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.entities.UserJpaEntity;
import pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.repositories.UserJpaRepository;

import java.util.Optional;

/**
 * ADAPTADOR del repositorio: implementa el puerto del dominio con Spring Data JPA.
 * Traduce entre el modelo de dominio (User) y el de persistencia (UserJpaEntity).
 */
@Repository
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        var entity = user.getId() == null
                ? new UserJpaEntity()
                : jpaRepository.findById(user.getId()).orElseThrow();
        entity.setNombre(user.getNombre());
        entity.setCorreo(user.getCorreo());
        entity.setPasswordHash(user.getPasswordHash());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public boolean existsByCorreo(String correo) {
        return jpaRepository.existsByCorreo(correo);
    }

    @Override
    public Optional<User> findByCorreo(String correo) {
        return jpaRepository.findByCorreo(correo).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    // Modelo de persistencia -> modelo de dominio
    private User toDomain(UserJpaEntity entity) {
        return User.restore(entity.getId(), entity.getNombre(), entity.getCorreo(), entity.getPasswordHash());
    }
}
