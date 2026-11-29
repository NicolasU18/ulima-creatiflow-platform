package pe.edu.ulima.creatiflow.iam.domain;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.Session;
import pe.edu.ulima.creatiflow.iam.domain.model.valueobjects.Credentials;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SessionTest {

    @Test
    void sessionLastsEightHours() {
        var now = Instant.parse("2026-10-12T08:00:00Z");

        var session = Session.open(1L, now);

        assertThat(session.isActiveAt(now.plus(Duration.ofHours(7)))).isTrue();
        assertThat(session.isActiveAt(now.plus(Duration.ofHours(8)))).isFalse();
    }

    @Test
    void everySessionGetsADifferentToken() {
        var now = Instant.now();

        assertThat(Session.open(1L, now).getToken()).isNotEqualTo(Session.open(1L, now).getToken());
    }

    @Test
    void credentialsRequireEmailAndPassword() {
        assertThatThrownBy(() -> new Credentials("", ""))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("correo", "El correo es obligatorio.")
                        .containsEntry("password", "La contraseña es obligatoria."));
        assertThat(new Credentials(" ANA@correo.com ", "x").correo()).isEqualTo("ana@correo.com");
    }
}
