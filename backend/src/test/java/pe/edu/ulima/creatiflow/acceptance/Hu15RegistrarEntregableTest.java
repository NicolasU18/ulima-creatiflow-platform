package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-15 Registrar entregable. */
@DisplayName("HU-15 Registrar entregable")
class Hu15RegistrarEntregableTest extends AcceptanceTest {

    private String token;

    /** Dado que el usuario tiene acceso al proyecto propio Identidad visual (inicia el 12/10/2026). */
    private long identidadVisual() throws Exception {
        token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");
        return createProject(token, clienteId, "Identidad visual", "2026-10-12", "2026-10-30").id();
    }

    @Test
    @DisplayName("Esc. 1: Registro exitoso de entregable")
    void registroExitoso() throws Exception {
        var projectId = identidadVisual();

        var response = createDeliverable(token, projectId, "Manual de marca", "2026-10-30");

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body().path("titulo").asString()).isEqualTo("Manual de marca");
        assertThat(response.body().path("fechaEntrega").asString()).isEqualTo("2026-10-30");
        assertThat(response.body().path("proyectoId").asLong()).isEqualTo(projectId);
        assertThat(response.body().path("estado").asString()).isEqualTo("PENDIENTE");
        assertThat(get("/api/v1/projects/" + projectId + "/deliverables", token).body().size()).isEqualTo(1);
    }

    @Test
    @DisplayName("Esc. 2: Entregable sin fecha")
    void entregableSinFecha() throws Exception {
        var projectId = identidadVisual();

        var response = createDeliverable(token, projectId, "Manual de marca", "");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("fechaEntrega")).isEqualTo("La fecha de entrega es obligatoria.");
        assertThat(get("/api/v1/projects/" + projectId + "/deliverables", token).body().isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Esc. 3: Fecha anterior al inicio del proyecto")
    void fechaAnteriorAlInicio() throws Exception {
        var projectId = identidadVisual();

        var response = createDeliverable(token, projectId, "Manual de marca", "2026-10-01");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("fechaEntrega")).isEqualTo("La fecha no puede ser anterior al inicio del proyecto.");
    }

    @Test
    @DisplayName("Esc. 4: Entregable sin título")
    void entregableSinTitulo() throws Exception {
        var projectId = identidadVisual();

        var response = createDeliverable(token, projectId, "  ", "2026-10-30");

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error("titulo")).isEqualTo("El título es obligatorio.");
    }

    @Test
    @DisplayName("Extra: no se registran entregables en proyectos ajenos")
    void proyectoAjeno() throws Exception {
        var projectId = identidadVisual();
        var intruso = newFreelancer();

        var response = createDeliverable(intruso, projectId, "Intruso", "2026-10-30");

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.detail()).isEqualTo("Proyecto no encontrado.");
    }
}
