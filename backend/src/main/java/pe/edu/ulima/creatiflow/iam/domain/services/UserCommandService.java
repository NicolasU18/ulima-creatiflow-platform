package pe.edu.ulima.creatiflow.iam.domain.services;

import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignInCommand;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignOutCommand;
import pe.edu.ulima.creatiflow.iam.domain.model.commands.SignUpCommand;
import pe.edu.ulima.creatiflow.iam.domain.model.valueobjects.AuthenticatedSession;

public interface UserCommandService {
    User handle(SignUpCommand command);

    AuthenticatedSession handle(SignInCommand command);

    void handle(SignOutCommand command);
}
