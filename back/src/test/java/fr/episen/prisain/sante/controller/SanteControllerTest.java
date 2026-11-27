package fr.episen.prisain.sante.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SanteController.class)
class SanteControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void santeRepondOk() throws Exception {
        mvc.perform(get("/api/sante"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("OK"))
                .andExpect(jsonPath("$.environnement").value("local"));
    }
}
