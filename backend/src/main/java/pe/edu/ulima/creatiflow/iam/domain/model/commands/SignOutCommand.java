package pe.edu.ulima.creatiflow.iam.domain.model.commands;

/** Event Storming: comando "Cerrar sesión". Invalida el token para que no se pueda volver a usar. */
public record SignOutCommand(String token) {
}
