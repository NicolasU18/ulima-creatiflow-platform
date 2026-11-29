package pe.edu.ulima.creatiflow.projects.interfaces.rest.transform;

import pe.edu.ulima.creatiflow.projects.domain.model.readmodels.ProjectView;
import pe.edu.ulima.creatiflow.projects.interfaces.rest.resources.ProjectResource;

/** Modelo de lectura -> mundo REST. */
public class ProjectResourceFromViewAssembler {

    public static ProjectResource toResourceFromView(ProjectView view) {
        var project = view.project();
        return new ProjectResource(
                project.getId(),
                project.getNombre(),
                project.getClientId().value(),
                view.clienteNombre(),
                project.getDescripcion(),
                project.getFechaInicio(),
                project.getFechaFin(),
                project.getEstado().name());
    }
}
