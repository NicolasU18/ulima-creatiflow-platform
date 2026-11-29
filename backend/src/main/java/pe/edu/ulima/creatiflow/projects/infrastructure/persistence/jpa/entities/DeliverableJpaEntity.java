package pe.edu.ulima.creatiflow.projects.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.DeliverableStatus;
import pe.edu.ulima.creatiflow.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;

import java.time.LocalDate;

/** Modelo de persistencia de un entregable (tabla entregables, script V5). El proyecto es una columna Long. */
@Entity
@Table(name = "entregables")
public class DeliverableJpaEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "proyecto_id", nullable = false)
    private Long proyectoId;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(name = "fecha_entrega", nullable = false)
    private LocalDate fechaEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeliverableStatus estado;

    @Column(name = "fecha_marcado")
    private LocalDate fechaMarcado;

    public Long getProyectoId() {
        return proyectoId;
    }

    public void setProyectoId(Long proyectoId) {
        this.proyectoId = proyectoId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public DeliverableStatus getEstado() {
        return estado;
    }

    public void setEstado(DeliverableStatus estado) {
        this.estado = estado;
    }

    public LocalDate getFechaMarcado() {
        return fechaMarcado;
    }

    public void setFechaMarcado(LocalDate fechaMarcado) {
        this.fechaMarcado = fechaMarcado;
    }
}
