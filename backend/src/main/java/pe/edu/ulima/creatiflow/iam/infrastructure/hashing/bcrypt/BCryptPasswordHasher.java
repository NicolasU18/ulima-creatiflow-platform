package pe.edu.ulima.creatiflow.iam.infrastructure.hashing.bcrypt;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.ulima.creatiflow.iam.domain.services.PasswordHasher;

/**
 * ADAPTADOR del puerto PasswordHasher con BCrypt: cada hash lleva su propia sal aleatoria
 * y es lento a propósito, para que adivinar contraseñas por fuerza bruta sea costoso.
 */
@Component
public class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String passwordHash) {
        return rawPassword != null && encoder.matches(rawPassword, passwordHash);
    }
}
