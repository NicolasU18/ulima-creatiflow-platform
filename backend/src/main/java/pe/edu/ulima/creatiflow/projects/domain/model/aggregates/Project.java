package pe.edu.ulima.creatiflow.projects.domain.model.aggregates;

import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ClientId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatus;
import pe.edu.ulima.creatiflow.shared.domain.validation.FieldErrors;
import pe.edu.ulima.creatiflow.shared.domain.validation.TextRules;

import java.time.LocalDate;

/**
 * Agregado "Proyecto" (HU-09 y HU-10).
 *
 * Regla 1 de agregados (invariantes verdaderas): nombre, cliente y fechas son obligatorios
 * y la fecha de fin nunca es anterior a la de inicio. Todo proyecto nuevo nace PENDIENTE.
 * Regla 2 (agregados pequeños): el proyecto NO contiene la lista de sus entregables;
 * cada Deliverable es otro agregado que apunta al proyecto por su id.
 * Regla 3 (referencia por identidad): el cliente es un ClientId, no un objeto Client de crm.
 */
public class Project {

    private final Long id;
    private final FreelancerId freelancerId;
    private final ClientId clientId;
    private final String nombre;
    private final String descripcion;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private ProjectStatus estado;

    private Project(Long id, FreelancerId freelancerId, ClientId clientId, String nombre, String descripcion,
                    LocalDate fechaInicio, LocalDate fechaFin, ProjectStatus estado) {
        this.id = id;
        this.freelancerId = freelancerId;
        this.clientId = clientId;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    /** Event Storming: comando "Crear proyecto". Inicio y fin iguales están permitidos (HU-09 esc. 6). */
    public static Project create(FreelancerId freelancerId, Long clienteId, String nombre, String descripcion,
                                 LocalDate fechaInicio, LocalDate fechaFin) {
        if (freelancerId == null) {
            throw new IllegalArgumentException("El proyecto debe pertenecer a un freelancer");
        }
        var cleanName = TextRules.clean(nombre);
        var cleanDescription = TextRules.clean(descripcion);
        var errors = new FieldErrors();

        if (cleanName.isEmpty()) {
            errors.add("nombre", "El nombre es obligatorio.");
        } else if (cleanName.length() > 150) {
            errors.add("nombre", "El nombre no puede superar 150 caracteres.");
        }
        if (clienteId == null) {
            errors.add("clienteId", "El cliente es obligatorio.");
        }
        if (fechaInicio == null) {
            errors.add("fechaInicio", "La fecha de inicio es obligatoria.");
        }
        if (fechaFin == null) {
            errors.add("fechaFin", "La fecha estimada de fin es obligatoria.");
        }
        if (fechaInicio != null && fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            errors.add("fechaFin", "La fecha de fin no puede ser anterior a la de inicio.");
        }
        if (cleanDescription.length() > 1000) {
            errors.add("descripcion", "La descripción no puede superar 1000 caracteres.");
        }
        errors.throwIfAny("Revisa los datos del proyecto.");

        return new Project(null, freelancerId, new ClientId(clienteId), cleanName, cleanDescription,
                fechaInicio, fechaFin, ProjectStatus.PENDIENTE);
    }

    /** Reconstruye un proyecto que ya existe (lo usa el adaptador del repositorio). Sin validar de nuevo. */
    public static Project restore(Long id, FreelancerId freelancerId, ClientId clientId, String nombre,
                                  String descripcion, LocalDate fechaInicio, LocalDate fechaFin, ProjectStatus estado) {
        return new Project(id, freelancerId, clientId, nombre, descripcion, fechaInicio, fechaFin, estado);
    }

    /**
     * Event Storming: comando "Registrar entregable" (HU-15).
     * El proyecto actúa como fábrica: conoce su fecha de inicio, que es la que limita la fecha de entrega.
     */
    public Deliverable registerDeliverable(String titulo, LocalDate fechaEntrega) {
        if (id == null) {
            throw new IllegalStateException("Solo un proyecto guardado puede tener entregables");
        }
        return Deliverable.register(new ProjectId(id), fechaInicio, titulo, fechaEntrega);
    }

    /**
     * Event Storming: comando "Actualizar estado del proyecto" (HU-12, adelanto del Sprint 2).
     * El estado solo avanza un paso (Pendiente -> En curso -> Finalizado) y no se puede finalizar
     * mientras haya entregables pendientes (HU-12 esc. 2). El número de pendientes lo cuenta el servicio
     * de aplicación, porque los entregables son otro agregado.
     */
    public void changeStatus(ProjectStatus nuevoEstado, long entregablesPendientes) {
        if (nuevoEstado != estado.next()) {
            throw new IllegalStateException("No se puede pasar de %s a %s.".formatted(estado.label(), nuevoEstado.label()));
        }
        if (nuevoEstado == ProjectStatus.FINALIZADO && entregablesPendientes > 0) {
            throw new IllegalStateException("No se puede finalizar: el proyecto tiene %d entregable(s) pendiente(s)."
                    .formatted(entregablesPendientes));
        }
        this.estado = nuevoEstado;
    }

    public Long getId() {
        return id;
    }

    public FreelancerId getFreelancerId() {
        return freelancerId;
    }

    public ClientId getClientId() {
        return clientId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public ProjectStatus getEstado() {
        return estado;
    }
}
