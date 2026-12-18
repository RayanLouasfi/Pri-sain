package fr.episen.prisain.openapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Régénère le contrat d'API versionné dans docs/openapi.json à chaque `./mvnw verify` (skill maj-openapi).
 * Un changement de route ou de DTO apparaît donc dans le diff de la pull request.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:openapi;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "springdoc.writer-with-default-pretty-printer=true",
        "springdoc.writer-with-order-by-keys=true"
})
@AutoConfigureMockMvc
class OpenApiExportTest {

    /** Les tests du back s'exécutent depuis back/ : le contrat va dans docs/ à la racine du dépôt. */
    private static final Path CONTRAT = Path.of("..", "docs", "openapi.json");

    @Autowired
    private MockMvc mvc;

    @Test
    void leContratOpenApiEstExporteDansDocs() throws Exception {
        String contrat = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertTrue(contrat.contains("/api/carte/etages/{etageId}"), "les routes de la carte figurent dans le contrat");
        assertTrue(contrat.contains("/api/detenus"), "les routes des détenus figurent dans le contrat");

        Files.writeString(CONTRAT, contrat.strip() + "\n", StandardCharsets.UTF_8);
    }
}
