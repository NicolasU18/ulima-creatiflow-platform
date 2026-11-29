package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-02 Iniciar sesión. */
@DisplayName("HU-02 Iniciar sesión")
class Hu02IniciarSesionTest extends AcceptanceTest {

    private static final String GENERIC = "El correo o la contraseña son incorrectos.";

    @Test
    @DisplayName("Esc. 1: Inicio de sesión exitoso")
    void inicioDeSesionExitoso() throws Exception {
        var correo = uniqueEmail("ana");
        signUp("Ana Torres", correo, "Clave2026");

        var response = signIn(correo, "Clave2026");

        assertThat(response.status()).isEqualTo(200);
        var token = response.body().path("token").asString();
        assertThat(token).isNotBlank();
        assertThat(response.body().path("user").path("correo").asString()).isEqualTo(correo);
        assertThat(response.body().path("user").has("password")).isFalse();
        // Con el token ya puede entrar a sus datos privados.
        assertThat(get("/api/v1/users/me", token).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("Esc. 2: Credenciales incorrectas")
    void credencialesIncorrectas() throws Exception {
        var correo = uniqueEmail("ana");
        signUp("Ana Torres", correo, "Clave2026");

        var response = signIn(correo, "OtraClave99");

        assertThat(response.status()).isEqualTo(401);
        assertThat(response.detail()).isEqualTo(GENERIC);
        assertThat(response.body().has("token")).isFalse();
    }

    @Test
    @DisplayName("Esc. 3: Acceso sin sesión")
    void accesoSinSesion() throws Exception {
        var withoutToken = post("/api/v1/clients", json("nombre", "Estudio Luna", "correo", "luna@correo.com"), null);
        var withFakeToken = get("/api/v1/users/me", "token-inventado");

        assertThat(withoutToken.status()).isEqualTo(401);
        assertThat(withoutToken.detail()).isEqualTo("Debes iniciar sesión para continuar.");
        assertThat(withFakeToken.status()).isEqualTo(401);
    }

    @Test
    @DisplayName("Esc. 4: Correo inexistente al iniciar sesión")
    void correoInexistente() throws Exception {
        var response = signIn("desconocido@correo.com", "Clave2026");

        assertThat(response.status()).isEqualTo(401);
        assertThat(response.detail()).isEqualTo(GENERIC);
    }

    @Test
    @DisplayName("Extra: cerrar sesión invalida el token")
    void cerrarSesionInvalidaElToken() throws Exception {
        var token = newFreelancer();

        assertThat(post("/api/v1/authentication/sign-out", null, token).status()).isEqualTo(204);

        assertThat(get("/api/v1/users/me", token).status()).isEqualTo(401);
    }
}
