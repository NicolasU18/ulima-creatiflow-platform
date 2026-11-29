package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-01 Registrar usuario: un @Test por escenario Gherkin del informe. */
@DisplayName("HU-01 Registrar usuario")
class Hu01RegistrarUsuarioTest extends AcceptanceTest {

    @Test
    @DisplayName("Esc. 1: Registro exitoso")
    void registroExitoso() throws Exception {
        var correo = uniqueEmail("ana");

        var response = signUp("Ana Torres", correo, "Clave2026");

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body().path("nombre").asString()).isEqualTo("Ana Torres");
        assertThat(response.body().path("correo").asString()).isEqualTo(correo);
        // "Y solicita iniciar sesión": el registro no abre sesión, no devuelve token.
        assertThat(response.body().has("token")).isFalse();
    }

    @Test
    @DisplayName("Esc. 2: Correo ya registrado")
    void correoYaRegistrado() throws Exception {
        var correo = uniqueEmail("ana");
        signUp("Ana Torres", correo, "Clave2026");

        var response = signUp("Otra persona", correo.toUpperCase(), "Clave2026");

        assertThat(response.status()).isEqualTo(409);
        assertThat(response.detail()).isEqualTo("El correo ya está registrado.");
        assertThat(response.error("correo")).isEqualTo("El correo ya está registrado.");
    }

    @Test
    @DisplayName("Esc. 3: Contraseña que no cumple el mínimo")
    void contrasenaCorta() throws Exception {
        var response = signUp("Ana", uniqueEmail("ana"), "Clave1");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("password")).isEqualTo("La contraseña debe tener al menos 8 caracteres.");
    }

    @Test
    @DisplayName("Esc. 4: Correo con formato inválido")
    void correoInvalido() throws Exception {
        var response = signUp("Ana", "ana-sin-arroba", "Clave2026");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("correo")).isEqualTo("El correo no tiene un formato válido.");
    }

    @Test
    @DisplayName("Esc. 5: Contraseña sin número")
    void contrasenaSinNumero() throws Exception {
        var response = signUp("Ana", uniqueEmail("ana"), "SoloLetras");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("password")).isEqualTo("La contraseña debe incluir números.");
    }

    @Test
    @DisplayName("Esc. 6: Protección de la contraseña")
    void proteccionDeLaContrasena() throws Exception {
        var correo = uniqueEmail("ana");

        var response = signUp("Ana Torres", correo, "Clave2026");

        // La API nunca devuelve la contraseña ni su hash...
        assertThat(response.body().has("password")).isFalse();
        assertThat(response.body().has("passwordHash")).isFalse();
        // ...y en la base de datos solo hay un hash BCrypt, no la contraseña legible.
        var stored = jdbc.queryForObject("select password_hash from usuarios where correo = ?", String.class, correo);
        assertThat(stored).startsWith("$2").doesNotContain("Clave2026");
    }

    @Test
    @DisplayName("Esc. 7: Contraseña sin letras")
    void contrasenaSinLetras() throws Exception {
        var response = signUp("Ana", uniqueEmail("ana"), "12345678");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("password")).isEqualTo("La contraseña debe incluir letras.");
        assertThat(jdbc.queryForObject("select count(*) from usuarios where nombre = 'Ana'", Integer.class)).isZero();
    }
}
