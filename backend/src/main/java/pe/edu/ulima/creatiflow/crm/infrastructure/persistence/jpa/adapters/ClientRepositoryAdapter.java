package pe.edu.ulima.creatiflow.crm.infrastructure.persistence.jpa.adapters;

import org.springframework.stereotype.Repository;
import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.crm.domain.repositories.ClientRepository;
import pe.edu.ulima.creatiflow.crm.infrastructure.persistence.jpa.entities.ClientJpaEntity;
import pe.edu.ulima.creatiflow.crm.infrastructure.persistence.jpa.repositories.ClientJpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * ADAPTADOR del repositorio (dominio Client <-> persistencia ClientJpaEntity).
 * Los datos opcionales vacíos se guardan como NULL: así la restricción única (usuario_id, correo)
 * no choca entre clientes que no tienen correo.
 */
@Repository
public class ClientRepositoryAdapter implements ClientRepository {

    private final ClientJpaRepository jpaRepository;

    public ClientRepositoryAdapter(ClientJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Client save(Client client) {
        var entity = client.getId() == null
                ? new ClientJpaEntity()
                : jpaRepository.findById(client.getId()).orElseThrow();
        entity.setUsuarioId(client.getFreelancerId().value());
        entity.setNombre(client.getNombre());
        entity.setEmpresa(nullIfEmpty(client.getEmpresa()));
        entity.setCorreo(nullIfEmpty(client.getCorreo()));
        entity.setTelefono(nullIfEmpty(client.getTelefono()));
        entity.setNotas(nullIfEmpty(client.getNotas()));
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public boolean existsByFreelancerIdAndCorreo(FreelancerId freelancerId, String correo) {
        return jpaRepository.existsByUsuarioIdAndCorreo(freelancerId.value(), correo);
    }

    @Override
    public List<Client> findAllByFreelancerId(FreelancerId freelancerId) {
        return jpaRepository.findAllByUsuarioId(freelancerId.value()).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Client> findByIdAndFreelancerId(Long clientId, FreelancerId freelancerId) {
        return jpaRepository.findByIdAndUsuarioId(clientId, freelancerId.value()).map(this::toDomain);
    }

    private Client toDomain(ClientJpaEntity entity) {
        return Client.restore(entity.getId(), new FreelancerId(entity.getUsuarioId()), entity.getNombre(),
                emptyIfNull(entity.getEmpresa()), emptyIfNull(entity.getCorreo()),
                emptyIfNull(entity.getTelefono()), emptyIfNull(entity.getNotas()));
    }

    private static String nullIfEmpty(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static String emptyIfNull(String value) {
        return value == null ? "" : value;
    }
}
