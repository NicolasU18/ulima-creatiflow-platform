package pe.edu.ulima.creatiflow.crm.domain.repositories;

import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.valueobjects.FreelancerId;

import java.util.List;
import java.util.Optional;

/** PUERTO del repositorio. Todas las búsquedas reciben el dueño: no existe "buscar cualquier cliente". */
public interface ClientRepository {

    Client save(Client client);

    boolean existsByFreelancerIdAndCorreo(FreelancerId freelancerId, String correo);

    List<Client> findAllByFreelancerId(FreelancerId freelancerId);

    Optional<Client> findByIdAndFreelancerId(Long clientId, FreelancerId freelancerId);
}
