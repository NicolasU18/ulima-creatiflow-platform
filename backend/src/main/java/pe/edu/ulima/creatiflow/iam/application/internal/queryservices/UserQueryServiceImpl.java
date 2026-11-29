package pe.edu.ulima.creatiflow.iam.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.Session;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.domain.model.queries.GetUserByIdQuery;
import pe.edu.ulima.creatiflow.iam.domain.model.queries.GetUserIdBySessionTokenQuery;
import pe.edu.ulima.creatiflow.iam.domain.repositories.SessionRepository;
import pe.edu.ulima.creatiflow.iam.domain.repositories.UserRepository;
import pe.edu.ulima.creatiflow.iam.domain.services.UserQueryService;

import java.time.Instant;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserQueryServiceImpl implements UserQueryService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    public UserQueryServiceImpl(UserRepository userRepository, SessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    /** Un token sirve solo si existe (no se cerró la sesión) y no ha vencido. */
    @Override
    public Optional<Long> handle(GetUserIdBySessionTokenQuery query) {
        if (query.token() == null || query.token().isBlank()) {
            return Optional.empty();
        }
        var now = Instant.now();
        return sessionRepository.findByToken(query.token())
                .filter(session -> session.isActiveAt(now))
                .map(Session::getUserId);
    }
}
