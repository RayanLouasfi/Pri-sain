package fr.episen.prisain.carte.controller;

import fr.episen.prisain.carte.dto.CarteResponse;
import fr.episen.prisain.carte.dto.DetenuResumeResponse;
import fr.episen.prisain.carte.dto.EtageResponse;
import fr.episen.prisain.carte.dto.FicheDetenuResponse;
import fr.episen.prisain.carte.service.CarteService;
import fr.episen.prisain.carte.service.RechercheInvalideException;
import fr.episen.prisain.carte.service.RessourceIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US1 · Visualiser la carte. Le zoom et le dézoom sont gérés par le front (Leaflet), sans appel à l'API. */
@RestController
@RequestMapping("/api/carte")
public class CarteController {

    private final CarteService service;

    public CarteController(CarteService service) {
        this.service = service;
    }

    @GetMapping("/etages")
    public List<EtageResponse> listerEtages() {
        return service.listerEtages();
    }

    @GetMapping("/etages/{etageId}")
    public CarteResponse carte(@PathVariable("etageId") Long etageId,
                               @RequestParam(name = "zoneId", required = false) Long zoneId) {
        return service.construireCarte(etageId, zoneId);
    }

    @GetMapping("/detenus")
    public List<DetenuResumeResponse> rechercher(@RequestParam(name = "q", defaultValue = "") String texte) {
        return service.rechercher(texte);
    }

    @GetMapping("/detenus/{numeroEcrou}")
    public FicheDetenuResponse fiche(@PathVariable("numeroEcrou") String numeroEcrou) {
        return service.chargerFiche(numeroEcrou);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail introuvable(RessourceIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RechercheInvalideException.class)
    public ProblemDetail rechercheInvalide(RechercheInvalideException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
