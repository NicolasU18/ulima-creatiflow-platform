package pe.edu.ulima.creatiflow.projects.domain.services;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetDeliverablesByProjectQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.queries.GetPendingDeliverablesQuery;
import pe.edu.ulima.creatiflow.projects.domain.model.readmodels.PendingDeliverableView;

import java.util.List;

public interface DeliverableQueryService {
    List<Deliverable> handle(GetDeliverablesByProjectQuery query);

    List<PendingDeliverableView> handle(GetPendingDeliverablesQuery query);
}
