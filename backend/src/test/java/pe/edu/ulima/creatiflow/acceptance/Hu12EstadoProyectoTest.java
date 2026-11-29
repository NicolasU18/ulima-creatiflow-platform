package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-12 Actualizar estado del proyecto (adelanto del Sprint 2). */
@DisplayName("HU-12 Actualizar estado del proyecto (extra)")
class Hu12EstadoProyectoTest extends AcceptanceTest {

    private String token;

    private long identidadVisual() throws Exception {
        token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");
        return createProject(token, clienteId, "Identidad visual", "2026-10-12", "2026-10-30").id();
    }

    private String status(long projectId) throws Exception {
        return get("/api/v1/projects/" + projectId, token).body().path("estado").asString();
    }

    private AcceptanceTest.Response change(long projectId, String estado) throws Exception {
        return patch("/api/v1/projects/" + projectId + "/status", json("estado", estado), token);
    }

    @Test
    @DisplayName("Esc. 1: Cambio de estado exitoso")
    void cambioExitoso() throws Exception {
        var projectId = identidadVisual();

        var response = change(projectId, "EN_CURSO");

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().path("estado").asString()).isEqualTo("EN_CURSO");
        assertThat(response.body().path("clienteNombre").asString()).isEqualTo("Estudio Luna");
        assertThat(status(projectId)).isEqualTo("EN_CURSO");
    }

    @Test
    @DisplayName("Esc. 2: Finalizar con entregables pendientes")
    void finalizarConPendientes() throws Exception {
        var projectId = identidadVisual();
        createDeliverable(token, projectId, "Manual de marca", "2026-10-30");
        change(projectId, "EN_CURSO");

        var response = change(projectId, "FINALIZADO");

        assertThat(response.status()).isEqualTo(409);
        assertThat(response.detail()).isEqualTo("No se puede finalizar: el proyecto tiene 1 entregable(s) pendiente(s).");
        assertThat(status(projectId)).isEqualTo("EN_CURSO");
    }

    @Test
    @DisplayName("Esc. 3: Finalización con todos los entregables completos")
    void finalizarConTodoEntregado() throws Exception {
        var projectId = identidadVisual();
        markDelivered(createDeliverable(token, projectId, "Manual de marca", "2026-10-30").id());
        change(projectId, "EN_CURSO");

        var response = change(projectId, "FINALIZADO");

        assertThat(response.status()).isEqualTo(200);
        assertThat(status(projectId)).isEqualTo("FINALIZADO");
    }

    @Test
    @DisplayName("Esc. 4: Estado ajeno al catálogo")
    void estadoAjenoAlCatalogo() throws Exception {
        var projectId = identidadVisual();

        var response = change(projectId, "CANCELADO");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("estado")).isEqualTo("El estado debe ser Pendiente, En curso o Finalizado.");
        assertThat(status(projectId)).isEqualTo("PENDIENTE");
    }

    @Test
    @DisplayName("Extra: el estado solo avanza un paso")
    void soloAvanzaUnPaso() throws Exception {
        var projectId = identidadVisual();

        var salto = change(projectId, "FINALIZADO");
        var mismo = change(projectId, "PENDIENTE");

        assertThat(salto.status()).isEqualTo(409);
        assertThat(salto.detail()).isEqualTo("No se puede pasar de Pendiente a Finalizado.");
        assertThat(mismo.detail()).isEqualTo("No se puede pasar de Pendiente a Pendiente.");
    }

    @Test
    @DisplayName("Extra: no se cambia el estado de un proyecto ajeno")
    void proyectoAjeno() throws Exception {
        var projectId = identidadVisual();
        var intruso = newFreelancer();

        var response = patch("/api/v1/projects/" + projectId + "/status", json("estado", "EN_CURSO"), intruso);

        assertThat(response.status()).isEqualTo(404);
        assertThat(status(projectId)).isEqualTo("PENDIENTE");
    }
}
