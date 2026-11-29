package pe.edu.ulima.creatiflow.projects.domain.model.readmodels;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Deliverable;

/** Modelo de lectura de HU-17: el entregable con el nombre de su proyecto y de su cliente. */
public record PendingDeliverableView(Deliverable deliverable, String proyectoNombre, String clienteNombre) {
}
