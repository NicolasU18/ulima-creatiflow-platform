package pe.edu.ulima.creatiflow.crm.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.commands.RegisterClientCommand;
import pe.edu.ulima.creatiflow.crm.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.crm.domain.repositories.ClientRepository;
import pe.edu.ulima.creatiflow.crm.domain.services.ClientCommandService;
import pe.edu.ulima.creatiflow.shared.application.exceptions.ResourceConflictException;

/** Servicio de aplicación de HU-05: el agregado valida; aquí se revisa el duplicado (necesita el repositorio). */
@Service
@Transactional
public class ClientCommandServiceImpl implements ClientCommandService {

    private final ClientRepository clientRepository;

    public ClientCommandServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Client handle(RegisterClientCommand command) {
        var client = Client.register(new FreelancerId(command.freelancerId()), command.nombre(), command.empresa(),
                command.correo(), command.telefono(), command.notas());
        // El correo no se repite dentro de la MISMA cartera (esc. 4); en otra cartera sí (esc. 6).
        if (client.hasCorreo()
                && clientRepository.existsByFreelancerIdAndCorreo(client.getFreelancerId(), client.getCorreo())) {
            throw new ResourceConflictException("correo", "Ya tienes un cliente registrado con ese correo.");
        }
        return clientRepository.save(client);
    }
}
