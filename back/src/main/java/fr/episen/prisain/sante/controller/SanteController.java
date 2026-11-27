package fr.episen.prisain.sante.controller;

import fr.episen.prisain.sante.dto.SanteResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Point de contrôle utilisé par le front et par le pipeline pour vérifier un déploiement. */
@RestController
@RequestMapping("/api/sante")
public class SanteController {

    private final String environnement;

    public SanteController(@Value("${prisain.environnement:local}") String environnement) {
        this.environnement = environnement;
    }

    @GetMapping
    public SanteResponse sante() {
        return new SanteResponse("OK", "prisain-back", environnement);
    }
}
