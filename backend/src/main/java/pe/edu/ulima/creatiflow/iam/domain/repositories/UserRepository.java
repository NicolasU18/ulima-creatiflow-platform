package pe.edu.ulima.creatiflow.iam.domain.repositories;

import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;

import java.util.Optional;

/** PUERTO del repositorio: habla el lenguaje del dominio y no sabe nada de JPA. */
public interface UserRepository {

    User save(User user);

    boolean existsByCorreo(String correo);

    Optional<User> findByCorreo(String correo);

    Optional<User> findById(Long id);
}
