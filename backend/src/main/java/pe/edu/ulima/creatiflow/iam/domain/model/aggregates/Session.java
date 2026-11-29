package pe.edu.ulima.creatiflow.iam.domain.model.aggregates;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

/**
 * Agregado "Sesión" (HU-02). Representa un inicio de sesión: un token aleatorio que vence a las 8 horas.
 * Regla 3 de agregados (referencia por identidad): guarda el id del usuario, no el objeto User.
 * Cerrar sesión borra la sesión, así el token ya no se puede reutilizar.
 */
public class Session {

    public static final Duration DURATION = Duration.ofHours(8);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Long id;
    private final String token;
    private final Long userId;
    private final Instant expiresAt;

    private Session(Long id, String token, Long userId, Instant expiresAt) {
        this.id = id;
        this.token = token;
        this.userId = userId;
        this.expiresAt = expiresAt;
    }

    /** Event Storming: comando "Iniciar sesión" -> se abre una sesión nueva con un token imposible de adivinar. */
    public static Session open(Long userId, Instant now) {
        if (userId == null) {
            throw new IllegalArgumentException("La sesión debe pertenecer a un usuario");
        }
        var bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        var token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new Session(null, token, userId, now.plus(DURATION));
    }

    public static Session restore(Long id, String token, Long userId, Instant expiresAt) {
        return new Session(id, token, userId, expiresAt);
    }

    public boolean isActiveAt(Instant now) {
        return now.isBefore(expiresAt);
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
