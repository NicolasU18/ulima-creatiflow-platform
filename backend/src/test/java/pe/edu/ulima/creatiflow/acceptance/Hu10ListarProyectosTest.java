package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-10 Listar proyectos y filtrar por estado. */
@DisplayName("HU-10 Listar proyectos y filtrar por estado")
class Hu10ListarProyectosTest extends AcceptanceTest {

    private static List<String> names(JsonNode array) {
        var result = new ArrayList<String>();
        array.forEach(node -> result.add(node.path("nombre").asString()));
        return result;
    }

    /** Freelancer con un proyecto en cada estado. Devuelve su token. */
    private String freelancerWithProjectsInEveryState() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");
        createProject(token, clienteId, "Pendiente 1", "2026-10-01", "2026-10-20");
        setProjectStatus(createProject(token, clienteId, "En curso 1", "2026-10-01", "2026-10-25").id(), "EN_CURSO");
        setProjectStatus(createProject(token, clienteId, "Finalizado 1", "2026-09-01", "2026-09-30").id(), "FINALIZADO");
        return token;
    }

    @Test
    @DisplayName("Esc. 1: Listado de proyectos")
    void listadoDeProyectos() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");
        for (int i = 1; i <= 4; i++) {
            createProject(token, clienteId, "Proyecto " + i, "2026-10-01", "2026-10-1" + i);
        }

        var response = get("/api/v1/projects", token);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().size()).isEqualTo(4);
        var first = response.body().get(0);
        assertThat(first.path("nombre").asString()).isEqualTo("Proyecto 1");
        assertThat(first.path("clienteNombre").asString()).isEqualTo("Estudio Luna");
        assertThat(first.path("estado").asString()).isEqualTo("PENDIENTE");
        assertThat(first.path("fechaFin").asString()).isEqualTo("2026-10-11");
    }

    @Test
    @DisplayName("Esc. 2: Filtro por estado")
    void filtroPorEstado() throws Exception {
        var token = freelancerWithProjectsInEveryState();

        var response = get("/api/v1/projects?estado=EN_CURSO", token);

        assertThat(names(response.body())).containsExactly("En curso 1");
    }

    @Test
    @DisplayName("Esc. 3: Filtro sin resultados")
    void filtroSinResultados() throws Exception {
        var token = newFreelancer();
        var clienteId = createClient(token, "Estudio Luna", "", "luna@correo.com");
        createProject(token, clienteId, "Pendiente 1", "2026-10-01", "2026-10-20");

        var response = get("/api/v1/projects?estado=FINALIZADO", token);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Esc. 4: Ocultamiento de proyectos de otros usuarios")
    void ocultamientoDeProyectosAjenos() throws Exception {
        var otro = freelancerWithProjectsInEveryState();
        var token = newFreelancer();
        var clienteId = createClient(token, "Mi cliente", "", "mio@correo.com");
        var mine = createProject(token, clienteId, "Mi proyecto", "2026-10-01", "2026-10-20");

        assertThat(names(get("/api/v1/projects", token).body())).containsExactly("Mi proyecto");
        // Tampoco puede abrir el detalle de un proyecto ajeno.
        var ajeno = get("/api/v1/projects", otro).body().get(0).path("id").asLong();
        assertThat(get("/api/v1/projects/" + ajeno, token).status()).isEqualTo(404);
        assertThat(get("/api/v1/projects/" + mine.id(), token).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("Esc. 5: Filtro Todos")
    void filtroTodos() throws Exception {
        var token = freelancerWithProjectsInEveryState();

        var response = get("/api/v1/projects?estado=TODOS", token);

        assertThat(names(response.body())).containsExactlyInAnyOrder("Pendiente 1", "En curso 1", "Finalizado 1");
    }

    @Test
    @DisplayName("Esc. 6: Filtro con estado no previsto")
    void filtroConEstadoNoPrevisto() throws Exception {
        var token = freelancerWithProjectsInEveryState();

        var response = get("/api/v1/projects?estado=CANCELADO", token);

        // La API no aplica el filtro; el frontend conserva el último filtro válido.
        assertThat(response.status()).isEqualTo(400);
        assertThat(response.detail()).isEqualTo("El estado indicado no es válido.");
    }
}
