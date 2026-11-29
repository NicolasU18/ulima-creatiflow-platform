package pe.edu.ulima.creatiflow.iam.domain.services;

/**
 * PUERTO del dominio para proteger contraseñas. El dominio no sabe qué algoritmo se usa:
 * la implementación (BCrypt) vive en infrastructure/hashing.
 */
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String passwordHash);
}
