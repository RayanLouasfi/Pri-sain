package fr.episen.prisain.detenu.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** De l'API jusqu'à la base, avec les migrations Flyway, sur une base H2 en mémoire (aucun serveur requis). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:prisain;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class DetenuApiTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions creer(String nom, String numeroEcrou) throws Exception {
        return mvc.perform(post("/api/detenus").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom":"%s","prenom":"Jean","numeroEcrou":"%s"}""".formatted(nom, numeroEcrou)));
    }

    @Test
    void unDetenuCreeApparaitDansLaListeEtSonNumeroDEcrouEstUnique() throws Exception {
        creer("Martin", "ec-100").andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroEcrou").value("EC-100"));

        mvc.perform(get("/api/detenus"))
                .andExpect(jsonPath("$[0].nom").value("Martin"));

        creer("Durand", "EC-100").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Le numéro d'écrou EC-100 existe déjà."));
    }

    @Test
    void unChampVideEstRefuse() throws Exception {
        creer("", "EC-200").andExpect(status().isBadRequest());
    }
}
