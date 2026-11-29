package pe.edu.ulima.creatiflow.projects.domain.model.readmodels;

import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;

/**
 * Modelo de lectura (Event Storming: nota verde): el proyecto junto con el nombre de su cliente,
 * que se obtiene de crm a través de la ACL. HU-10 pide ver el cliente en la lista.
 */
public record ProjectView(Project project, String clienteNombre) {
}
