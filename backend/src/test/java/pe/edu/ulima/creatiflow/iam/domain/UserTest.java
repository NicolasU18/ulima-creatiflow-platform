package pe.edu.ulima.creatiflow.iam.domain;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.iam.domain.model.aggregates.User;
import pe.edu.ulima.creatiflow.iam.domain.services.PasswordHasher;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Invariantes del agregado User probadas SIN Spring, base de datos ni servidor web:
 * el dominio es Java puro, así que estas pruebas tardan milisegundos.
 */
class UserTest {

    /** Hasher falso para la prueba: el dominio solo conoce el puerto, no BCrypt. */
    private static final PasswordHasher FAKE_HASHER = new PasswordHasher() {
        @Override
        public String hash(String rawPassword) {
            return "hash(" + rawPassword + ")";
        }

        @Override
        public boolean matches(String rawPassword, String passwordHash) {
            return hash(rawPassword).equals(passwordHash);
        }
    };

    @Test
    void registerKeepsOnlyTheHashAndNormalizesTheEmail() {
        var user = User.register("  Ana Torres ", "ANA@Correo.com", "Clave2026", FAKE_HASHER);

        assertThat(user.getNombre()).isEqualTo("Ana Torres");
        assertThat(user.getCorreo()).isEqualTo("ana@correo.com");
        assertThat(user.getPasswordHash()).isEqualTo("hash(Clave2026)");
    }

    @Test
    void allInvalidFieldsAreReportedTogether() {
        assertThatThrownBy(() -> User.register("", "ana-sin-arroba", "Clave1", FAKE_HASHER))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("nombre", "El nombre es obligatorio.")
                        .containsEntry("correo", "El correo no tiene un formato válido.")
                        .containsEntry("password", "La contraseña debe tener al menos 8 caracteres."));
    }

    @Test
    void passwordNeedsLettersAndNumbers() {
        assertThatThrownBy(() -> User.register("Ana", "ana@correo.com", "SoloLetras", FAKE_HASHER))
                .hasMessage("Revisa los datos del formulario.")
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("password", "La contraseña debe incluir números."));
        assertThatThrownBy(() -> User.register("Ana", "ana@correo.com", "12345678", FAKE_HASHER))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("password", "La contraseña debe incluir letras."));
    }

    @Test
    void nameCannotExceed100Characters() {
        assertThatThrownBy(() -> User.register("A".repeat(101), "ana@correo.com", "Clave2026", FAKE_HASHER))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("nombre", "El nombre no puede superar 100 caracteres."));
    }

    @Test
    void passwordMatchesComparesAgainstTheHash() {
        var user = User.register("Ana", "ana@correo.com", "Clave2026", FAKE_HASHER);

        assertThat(user.passwordMatches("Clave2026", FAKE_HASHER)).isTrue();
        assertThat(user.passwordMatches("OtraClave1", FAKE_HASHER)).isFalse();
    }
}
