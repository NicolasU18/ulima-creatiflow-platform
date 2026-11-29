package pe.edu.ulima.creatiflow.projects.domain.model.aggregates;

import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.DeliverableStatus;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectId;
import pe.edu.ulima.creatiflow.shared.domain.validation.FieldErrors;
import pe.edu.ulima.creatiflow.shared.domain.validation.TextRules;

import java.time.LocalDate;

/**
 * Agregado "Entregable" (HU-15 y HU-17).
 * Regla 1: título y fecha son obligatorios y la fecha no puede ser anterior al inicio del proyecto.
 * Regla 3: el proyecto es un ProjectId. Todo entregable nuevo nace PENDIENTE.
 */
public class Deliverable {

    private final Long id;
    private final ProjectId projectId;
    private final String titulo;
    private final LocalDate fechaEntrega;
    private final DeliverableStatus estado;
    private final LocalDate fechaMarcado;

    private Deliverable(Long id, ProjectId projectId, String titulo, LocalDate fechaEntrega,
                        DeliverableStatus estado, LocalDate fechaMarcado) {
        this.id = id;
        this.projectId = projectId;
        this.titulo = titulo;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
        this.fechaMarcado = fechaMarcado;
    }

    /** Se crea desde Project.registerDeliverable(...), que aporta la fecha de inicio del proyecto. */
    static Deliverable register(ProjectId projectId, LocalDate inicioDelProyecto, String titulo, LocalDate fechaEntrega) {
        var cleanTitle = TextRules.clean(titulo);
        var errors = new FieldErrors();

        if (cleanTitle.isEmpty()) {
            errors.add("titulo", "El título es obligatorio.");
        } else if (cleanTitle.length() > 150) {
            errors.add("titulo", "El título no puede superar 150 caracteres.");
        }
        if (fechaEntrega == null) {
            errors.add("fechaEntrega", "La fecha de entrega es obligatoria.");
        } else if (fechaEntrega.isBefore(inicioDelProyecto)) {
            errors.add("fechaEntrega", "La fecha no puede ser anterior al inicio del proyecto.");
        }
        errors.throwIfAny("Revisa los datos del entregable.");

        return new Deliverable(null, projectId, cleanTitle, fechaEntrega, DeliverableStatus.PENDIENTE, null);
    }

    public static Deliverable restore(Long id, ProjectId projectId, String titulo, LocalDate fechaEntrega,
                                      DeliverableStatus estado, LocalDate fechaMarcado) {
        return new Deliverable(id, projectId, titulo, fechaEntrega, estado, fechaMarcado);
    }

    public boolean isPending() {
        return estado == DeliverableStatus.PENDIENTE;
    }

    public Long getId() {
        return id;
    }

    public ProjectId getProjectId() {
        return projectId;
    }

    public String getTitulo() {
        return titulo;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public DeliverableStatus getEstado() {
        return estado;
    }

    public LocalDate getFechaMarcado() {
        return fechaMarcado;
    }
}
