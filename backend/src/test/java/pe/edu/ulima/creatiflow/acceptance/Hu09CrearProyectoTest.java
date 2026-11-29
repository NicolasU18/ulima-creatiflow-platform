package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-09 Crear proyecto. */
@DisplayName("HU-09 Crear proyecto")
class Hu09CrearProyectoTest extends AcceptanceTest {

    @Test
    @DisplayName("Esc. 1: Creación exitosa de proyecto")
    void creacionExitosa() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "Estudio Luna SAC", "contacto@estudioluna.pe");

        var response = createProject(token, clienteId, "Identidad visual", "2026-10-12", "2026-10-30");

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body().path("nombre").asString()).isEqualTo("Identidad visual");
        assertThat(response.body().path("clienteId").asLong()).isEqualTo(clienteId);
        assertThat(response.body().path("clienteNombre").asString()).isEqualTo("Estudio Luna");
        assertThat(response.body().path("fechaInicio").asString()).isEqualTo("2026-10-12");
        assertThat(response.body().path("estado").asString()).isEqualTo("PENDIENTE");
    }

    @Test
    @DisplayName("Esc. 2: Proyecto sin cliente")
    void proyectoSinCliente() throws Exception {
        var token = newFreelancer();

        // El formulario del frontend envía "" cuando no se elige cliente.
        var response = post("/api/v1/projects", json("nombre", "Sin cliente", "clienteId", "",
                "fechaInicio", "2026-10-12", "fechaFin", "2026-10-30"), token);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("clienteId")).isEqualTo("El cliente es obligatorio.");
    }

    @Test
    @DisplayName("Esc. 3: Fechas inconsistentes")
    void fechasInconsistentes() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");

        var response = createProject(token, clienteId, "Identidad visual", "2026-10-12", "2026-10-01");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("fechaFin")).isEqualTo("La fecha de fin no puede ser anterior a la de inicio.");
    }

    @Test
    @DisplayName("Esc. 4: Proyecto sin nombre")
    void proyectoSinNombre() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");

        var response = createProject(token, clienteId, "", "2026-10-12", "2026-10-30");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("nombre")).isEqualTo("El nombre es obligatorio.");
    }

    @Test
    @DisplayName("Esc. 5: Cliente perteneciente a otro usuario")
    void clienteDeOtroUsuario() throws Exception {
        var otro = newFreelancer();
        var clienteAjeno = createClient(otro, "Cliente Secreto", "Secreto SAC", "secreto@correo.com");
        var token = newFreelancer();

        var response = createProject(token, clienteAjeno, "Proyecto", "2026-10-12", "2026-10-30");

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.error("clienteId")).isEqualTo("El cliente seleccionado no existe en tu cartera.");
        assertThat(response.body().toString()).doesNotContain("Cliente Secreto", "secreto@correo.com");
    }

    @Test
    @DisplayName("Esc. 6: Fechas de inicio y fin iguales")
    void fechasIguales() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");

        var response = createProject(token, clienteId, "Entrega express", "2026-10-30", "2026-10-30");

        assertThat(response.status()).isEqualTo(201);
    }
}
