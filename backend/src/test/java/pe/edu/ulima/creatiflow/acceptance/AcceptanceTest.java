package pe.edu.ulima.creatiflow.acceptance;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Base de las pruebas de aceptación: levanta la aplicación completa en un puerto libre, con H2 en memoria
 * y los mismos scripts de Flyway que usa PostgreSQL, y habla con ella por HTTP real (como el frontend).
 * Cada prueba crea sus propios freelancers con correos únicos, así las pruebas no dependen unas de otras.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class AcceptanceTest {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    @Value("${local.server.port}")
    private int port;

    @Autowired
    protected JdbcTemplate jdbc;

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    /** Respuesta HTTP con el cuerpo ya convertido a JSON. */
    public record Response(int status, JsonNode body) {

        public String detail() {
            return body.path("detail").asString();
        }

        public String error(String field) {
            return body.path("errors").path(field).asString();
        }

        public long id() {
            return body.path("id").asLong();
        }
    }

    protected Response send(String method, String path, String body, String token) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        builder.method(method, body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        var response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        var text = response.body();
        return new Response(response.statusCode(), json.readTree(text == null || text.isBlank() ? "{}" : text));
    }

    protected Response get(String path, String token) throws Exception {
        return send("GET", path, null, token);
    }

    protected Response post(String path, String body, String token) throws Exception {
        return send("POST", path, body, token);
    }

    protected Response patch(String path, String body, String token) throws Exception {
        return send("PATCH", path, body, token);
    }

    /** Arma un JSON a partir de pares clave, valor: json("nombre", "Ana", "correo", "ana@correo.com"). */
    protected String json(Object... keysAndValues) {
        var map = new LinkedHashMap<String, Object>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return json.writeValueAsString(map);
    }

    /** Correo distinto en cada llamada: ana1@correo.com, ana2@correo.com... */
    protected static String uniqueEmail(String name) {
        return name + SEQUENCE.incrementAndGet() + "@correo.com";
    }

    // ---- Pasos reutilizables (los "Dado que..." de los escenarios) ----

    protected Response signUp(String nombre, String correo, String password) throws Exception {
        return post("/api/v1/authentication/sign-up", json("nombre", nombre, "correo", correo, "password", password), null);
    }

    protected Response signIn(String correo, String password) throws Exception {
        return post("/api/v1/authentication/sign-in", json("correo", correo, "password", password), null);
    }

    /** Un freelancer nuevo con sesión iniciada. Devuelve su token. */
    protected String newFreelancer() throws Exception {
        var correo = uniqueEmail("freelancer");
        signUp("Freelancer de prueba", correo, "Clave2026");
        return signIn(correo, "Clave2026").body().path("token").asString();
    }

    protected long createClient(String token, String nombre, String empresa, String correo) throws Exception {
        return post("/api/v1/clients", json("nombre", nombre, "empresa", empresa, "correo", correo,
                "telefono", "987 654 321", "notas", ""), token).id();
    }

    protected Response createProject(String token, long clienteId, String nombre, String inicio, String fin) throws Exception {
        return post("/api/v1/projects", json("nombre", nombre, "clienteId", clienteId, "descripcion", "",
                "fechaInicio", inicio, "fechaFin", fin), token);
    }

    protected Response createDeliverable(String token, long projectId, String titulo, String fecha) throws Exception {
        return post("/api/v1/projects/" + projectId + "/deliverables", json("titulo", titulo, "fechaEntrega", fecha), token);
    }

    /** Fuerza el estado de un proyecto en la base de datos (para preparar escenarios). */
    protected void setProjectStatus(long projectId, String estado) {
        jdbc.update("update proyectos set estado = ? where id = ?", estado, projectId);
    }

    /** Marca un entregable como ENTREGADO (HU-16 es del Sprint 2; aquí solo se prepara el escenario). */
    protected void markDelivered(long deliverableId) {
        jdbc.update("update entregables set estado = 'ENTREGADO', fecha_marcado = CURRENT_DATE where id = ?", deliverableId);
    }
}
