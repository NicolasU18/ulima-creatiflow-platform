package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-17 Consultar entregables pendientes. */
@DisplayName("HU-17 Consultar entregables pendientes")
class Hu17EntregablesPendientesTest extends AcceptanceTest {

    private static List<String> dates(JsonNode array) {
        var result = new ArrayList<String>();
        array.forEach(node -> result.add(node.path("fechaEntrega").asString()));
        return result;
    }

    private long projectOf(String token, String clientName, String projectName) throws Exception {
        var clienteId = createClient(token, clientName, "", "");
        return createProject(token, clienteId, projectName, "2026-10-01", "2026-11-30").id();
    }

    @Test
    @DisplayName("Esc. 1: Lista de pendientes ordenada")
    void listaOrdenada() throws Exception {
        var token = newFreelancer();
        var projectId = projectOf(token, "Estudio Luna", "Identidad visual");
        createDeliverable(token, projectId, "Propuesta de logotipo", "2026-10-20");
        createDeliverable(token, projectId, "Manual de marca", "2026-11-05");
        createDeliverable(token, projectId, "Bocetos", "2026-10-15");

        var response = get("/api/v1/deliverables/pending", token);

        assertThat(response.status()).isEqualTo(200);
        assertThat(dates(response.body())).containsExactly("2026-10-15", "2026-10-20", "2026-11-05");
        var first = response.body().get(0);
        assertThat(first.path("titulo").asString()).isEqualTo("Bocetos");
        assertThat(first.path("proyectoNombre").asString()).isEqualTo("Identidad visual");
        assertThat(first.path("clienteNombre").asString()).isEqualTo("Estudio Luna");
    }

    @Test
    @DisplayName("Esc. 2: Sin entregables pendientes")
    void sinPendientes() throws Exception {
        var token = newFreelancer();
        var projectId = projectOf(token, "Estudio Luna", "Identidad visual");
        markDelivered(createDeliverable(token, projectId, "Manual de marca", "2026-10-30").id());

        var response = get("/api/v1/deliverables/pending", token);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Esc. 3: Protección de pendientes de otros freelancers")
    void proteccionDePendientesAjenos() throws Exception {
        var otro = newFreelancer();
        createDeliverable(otro, projectOf(otro, "Cliente ajeno", "Proyecto ajeno"), "Pendiente ajeno", "2026-10-10");
        var token = newFreelancer();
        createDeliverable(token, projectOf(token, "Mi cliente", "Mi proyecto"), "Mi pendiente", "2026-10-11");

        var response = get("/api/v1/deliverables/pending", token);

        assertThat(response.body().size()).isEqualTo(1);
        assertThat(response.body().get(0).path("titulo").asString()).isEqualTo("Mi pendiente");
    }

    @Test
    @DisplayName("Esc. 4: Exclusión de entregables completados")
    void exclusionDeCompletados() throws Exception {
        var token = newFreelancer();
        var projectId = projectOf(token, "Estudio Luna", "Identidad visual");
        createDeliverable(token, projectId, "Pendiente", "2026-10-20");
        markDelivered(createDeliverable(token, projectId, "Entregado", "2026-10-14").id());

        var response = get("/api/v1/deliverables/pending", token);

        assertThat(response.body().size()).isEqualTo(1);
        assertThat(response.body().get(0).path("titulo").asString()).isEqualTo("Pendiente");
    }
}
