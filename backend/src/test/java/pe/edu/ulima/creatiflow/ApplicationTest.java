package pe.edu.ulima.creatiflow;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.acceptance.AcceptanceTest;

import static org.assertj.core.api.Assertions.assertThat;

/** La aplicación arranca, aplica los scripts de Flyway y publica su documentación OpenAPI. */
class ApplicationTest extends AcceptanceTest {

    @Test
    void openApiDocumentIsPublished() throws Exception {
        var response = get("/v3/api-docs", null);
        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().path("info").path("title").asString()).isEqualTo("CreatiFlow Platform");
    }

    @Test
    void errorsUseProblemDetailFormat() throws Exception {
        var response = get("/ruta-que-no-existe", null);
        assertThat(response.status()).isEqualTo(404);
        assertThat(response.body().path("status").asInt()).isEqualTo(404);
    }
}
