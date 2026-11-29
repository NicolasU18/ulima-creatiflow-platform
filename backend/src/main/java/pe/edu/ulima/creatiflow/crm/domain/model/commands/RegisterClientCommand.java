package pe.edu.ulima.creatiflow.crm.domain.model.commands;

/** Event Storming: comando "Registrar cliente" (HU-05). freelancerId sale del token, nunca del cuerpo. */
public record RegisterClientCommand(Long freelancerId, String nombre, String empresa,
                                    String correo, String telefono, String notas) {
}
