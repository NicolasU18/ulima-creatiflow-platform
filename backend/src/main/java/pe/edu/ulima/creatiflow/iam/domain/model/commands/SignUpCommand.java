package pe.edu.ulima.creatiflow.iam.domain.model.commands;

/** Event Storming: comando "Registrar usuario" (HU-01). */
public record SignUpCommand(String nombre, String correo, String password) {
}
