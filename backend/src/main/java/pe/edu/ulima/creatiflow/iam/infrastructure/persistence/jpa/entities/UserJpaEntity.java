package pe.edu.ulima.creatiflow.iam.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.ulima.creatiflow.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;

/** Modelo de persistencia de un usuario (tabla usuarios, script V1). Solo columnas, sin reglas. */
@Entity
@Table(name = "usuarios")
public class UserJpaEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String correo;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
