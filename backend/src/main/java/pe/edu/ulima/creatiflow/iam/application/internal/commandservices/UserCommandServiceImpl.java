package pe.edu.ulima.creatiflow.iam.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.Session;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignInCommand;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignOutCommand;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignUpCommand;
import pe.edu.ulima.creatiflow.iam.domain.model.valueobjects.AuthenticatedSession;
import pe.edu.ulima.creatiflow.iam.domain.model.valueobjects.Credentials;
import pe.edu.ulima.creatiflow.iam.domain.repositories.SessionRepository;
import pe.edu.ulima.creatiflow.iam.domain.repositories.UserRepository;
import pe.edu.ulima.creatiflow.iam.domain.services.PasswordHasher;
import pe.edu.ulima.creatiflow.iam.domain.services.UserCommandService;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceConflictException;
import pe.edu.ulima.creatiflow.shared.application.exceptions.UnauthorizedException;

import java.time.Instant;

/**
 * Servicio de aplicación: orquesta los casos de uso de la cuenta. NO contiene reglas de negocio
 * (esas viven en User, Credentials y Session): carga, delega y guarda.
 */
@Service
@Transactional
public class UserCommandServiceImpl implements UserCommandService {

    /** Mismo mensaje para correo inexistente y contraseña incorrecta (HU-02 esc. 2 y 4). */
    static final String INVALID_CREDENTIALS = "El correo o la contraseña son incorrectos.";

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final PasswordHasher passwordHasher;

    public UserCommandServiceImpl(UserRepository userRepository, SessionRepository sessionRepository,
                                  PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordHasher = passwordHasher;
    }

    /** HU-01: el agregado valida los datos; aquí solo se revisa que el correo no esté usado (requiere el repositorio). */
    @Override
    public User handle(SignUpCommand command) {
        var user = User.register(command.nombre(), command.correo(), command.password(), passwordHasher);
        if (userRepository.existsByCorreo(user.getCorreo())) {
            throw new ResourceConflictException("correo", "El correo ya está registrado.");
        }
        return userRepository.save(user);
    }

    /** HU-02: si las credenciales coinciden, abre una sesión nueva y devuelve su token. */
    @Override
    public AuthenticatedSession handle(SignInCommand command) {
        var credentials = new Credentials(command.correo(), command.password());
        var user = userRepository.findByCorreo(credentials.correo())
                .filter(found -> found.passwordMatches(credentials.password(), passwordHasher))
                .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS));
        var now = Instant.now();
        sessionRepository.deleteExpiredAt(now);
        var session = sessionRepository.save(Session.open(user.getId(), now));
        return new AuthenticatedSession(user, session);
    }

    /** Cerrar sesión: el token se borra y deja de servir. */
    @Override
    public void handle(SignOutCommand command) {
        sessionRepository.deleteByToken(command.token());
    }
}
