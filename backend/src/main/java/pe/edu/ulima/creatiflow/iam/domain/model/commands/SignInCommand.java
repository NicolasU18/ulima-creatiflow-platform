package pe.edu.ulima.creatiflow.iam.domain.model.commands;

/** Event Storming: comando "Iniciar sesión" (HU-02). */
public record SignInCommand(String correo, String password) {
}
