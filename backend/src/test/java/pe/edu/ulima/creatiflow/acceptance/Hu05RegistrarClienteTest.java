package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-05 Registrar cliente. */
@DisplayName("HU-05 Registrar cliente")
class Hu05RegistrarClienteTest extends AcceptanceTest {

    private Long countClients(String nombre) {
        return jdbc.queryForObject("select count(*) from clientes where nombre = ?", Long.class, nombre);
    }

    @Test
    @DisplayName("Esc. 1: Registro exitoso de cliente")
    void registroExitoso() throws Exception {
        var token = newFreelancer();

        var response = post("/api/v1/clients", json("nombre", "Estudio Luna", "empresa", "Estudio Luna SAC",
                "correo", "contacto@estudioluna.pe", "telefono", "987 654 321", "notas", ""), token);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body().path("nombre").asString()).isEqualTo("Estudio Luna");
        assertThat(response.body().path("correo").asString()).isEqualTo("contacto@estudioluna.pe");
        // Quedó guardado en la cartera del usuario de la sesión.
        var owner = jdbc.queryForObject("select usuario_id from clientes where id = ?", Long.class, response.id());
        assertThat(owner).isEqualTo(get("/api/v1/users/me", token).id());
    }

    @Test
    @DisplayName("Esc. 2: Cliente sin nombre")
    void clienteSinNombre() throws Exception {
        var token = newFreelancer();

        var response = post("/api/v1/clients", json("nombre", "", "correo", "sin-nombre@correo.com"), token);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("nombre")).isEqualTo("El nombre es obligatorio.");
    }

    @Test
    @DisplayName("Esc. 3: Cliente sin medio de contacto")
    void clienteSinMedioDeContacto() throws Exception {
        var token = newFreelancer();

        var response = post("/api/v1/clients", json("nombre", "Sin Contacto SRL"), token);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("contacto")).isEqualTo("Debe ingresar al menos un medio de contacto (correo o teléfono).");
        assertThat(countClients("Sin Contacto SRL")).isZero();
    }

    @Test
    @DisplayName("Esc. 4: Correo duplicado en la misma cartera")
    void correoDuplicadoEnLaMismaCartera() throws Exception {
        var token = newFreelancer();
        createClient(token, "Estudio Luna", "Estudio Luna SAC", "contacto@estudioluna.pe");

        var response = post("/api/v1/clients", json("nombre", "Otro estudio", "correo", "CONTACTO@estudioluna.pe"), token);

        assertThat(response.status()).isEqualTo(409);
        assertThat(response.error("correo")).isEqualTo("Ya tienes un cliente registrado con ese correo.");
    }

    @Test
    @DisplayName("Esc. 5: Registro sin campos opcionales")
    void registroSinCamposOpcionales() throws Exception {
        var token = newFreelancer();

        var response = post("/api/v1/clients", json("nombre", "Taller Quipu", "telefono", "945 111 222"), token);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body().path("empresa").asString()).isEmpty();
        assertThat(response.body().path("notas").asString()).isEmpty();
    }

    @Test
    @DisplayName("Esc. 6: Mismo correo en carteras de usuarios diferentes")
    void mismoCorreoEnCarterasDiferentes() throws Exception {
        var primero = newFreelancer();
        var segundo = newFreelancer();
        var body = json("nombre", "Estudio Luna", "correo", "contacto@estudioluna.pe");

        assertThat(post("/api/v1/clients", body, primero).status()).isEqualTo(201);
        assertThat(post("/api/v1/clients", body, segundo).status()).isEqualTo(201);
    }
}
