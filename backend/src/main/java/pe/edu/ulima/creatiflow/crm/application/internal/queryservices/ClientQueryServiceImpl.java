package pe.edu.ulima.creatiflow.crm.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.queries.GetClientByIdQuery;
import pe.edu.ulima.creatiflow.crm.domain.model.queries.GetClientsQuery;
import pe.edu.ulima.creatiflow.crm.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.crm.domain.repositories.ClientRepository;
import pe.edu.ulima.creatiflow.crm.domain.services.ClientQueryService;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ClientQueryServiceImpl implements ClientQueryService {

    private final ClientRepository clientRepository;

    public ClientQueryServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    /** HU-06: solo la cartera del freelancer (esc. 5), filtrada por nombre o empresa y en orden alfabético (esc. 1). */
    @Override
    public List<Client> handle(GetClientsQuery query) {
        var alphabetical = Collator.getInstance(Locale.forLanguageTag("es"));
        alphabetical.setStrength(Collator.PRIMARY);
        return clientRepository.findAllByFreelancerId(new FreelancerId(query.freelancerId())).stream()
                .filter(client -> client.matchesSearch(query.texto()))
                .sorted(Comparator.comparing(Client::getNombre, alphabetical))
                .toList();
    }

    @Override
    public Optional<Client> handle(GetClientByIdQuery query) {
        if (query.clientId() == null) {
            return Optional.empty();
        }
        return clientRepository.findByIdAndFreelancerId(query.clientId(), new FreelancerId(query.freelancerId()));
    }
}
