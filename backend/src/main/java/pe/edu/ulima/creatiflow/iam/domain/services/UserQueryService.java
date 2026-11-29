package pe.edu.ulima.creatiflow.iam.domain.services;

import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.domain.model.queries.GetUserByIdQuery;
import pe.edu.ulima.creatiflow.iam.domain.model.queries.GetUserIdBySessionTokenQuery;

import java.util.Optional;

public interface UserQueryService {
    Optional<User> handle(GetUserByIdQuery query);

    Optional<Long> handle(GetUserIdBySessionTokenQuery query);
}
