package pe.edu.ulima.creatiflow.acceptance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** HU-06 Consultar y buscar clientes. */
@DisplayName("HU-06 Consultar y buscar clientes")
class Hu06ConsultarClientesTest extends AcceptanceTest {

    private static List<String> names(JsonNode array) {
        var result = new ArrayList<String>();
        array.forEach(node -> result.add(node.path("nombre").asString()));
        return result;
    }

    @Test
    @DisplayName("Esc. 1: Listado de clientes")
    void listadoDeClientes() throws Exception {
        var token = newFreelancer();
        for (var nombre : List.of("Zeta Estudio", "Café Andino", "estudio Luna", "Ámbar Diseño", "Bruma Films")) {
            createClient(token, nombre, "", "");
        }

        var response = get("/api/v1/clients", token);

        assertThat(response.status()).isEqualTo(200);
        assertThat(names(response.body()))
                .containsExactly("Ámbar Diseño", "Bruma Films", "Café Andino", "estudio Luna", "Zeta Estudio");
    }

    @Test
    @DisplayName("Esc. 2: Búsqueda con coincidencias")
    void busquedaConCoincidencias() throws Exception {
        var token = newFreelancer();
        createClient(token, "Café Andino", "Café Andino", "");
        createClient(token, "Estudio Luna", "Estudio Luna SAC", "");

        var response = get("/api/v1/clients?q=andino", token);

        assertThat(names(response.body())).containsExactly("Café Andino");
    }

    @Test
    @DisplayName("Esc. 3: Búsqueda sin resultados")
    void busquedaSinResultados() throws Exception {
        var token = newFreelancer();
        createClient(token, "Café Andino", "", "");

        var response = get("/api/v1/clients?q=xyz", token);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Esc. 4: Búsqueda por empresa sin distinción de mayúsculas")
    void busquedaPorEmpresaSinMayusculas() throws Exception {
        var token = newFreelancer();
        createClient(token, "Ana Ruiz", "Estudio Luna SAC", "");
        createClient(token, "Café Andino", "Café Andino", "");

        var response = get("/api/v1/clients?q=LUNA", token);

        assertThat(names(response.body())).containsExactly("Ana Ruiz");
    }

    @Test
    @DisplayName("Esc. 5: Aislamiento de cartera")
    void aislamientoDeCartera() throws Exception {
        var primero = newFreelancer();
        var segundo = newFreelancer();
        createClient(primero, "Cliente del primero", "", "");
        createClient(segundo, "Cliente del segundo", "", "");

        var response = get("/api/v1/clients", primero);

        assertThat(names(response.body())).containsExactly("Cliente del primero");
    }
}
