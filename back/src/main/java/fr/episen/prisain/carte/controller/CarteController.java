package fr.episen.prisain.carte.controller;

import fr.episen.prisain.carte.dto.CarteResponse;
import fr.episen.prisain.carte.dto.DetenuResumeResponse;
import fr.episen.prisain.carte.dto.EtageResponse;
import fr.episen.prisain.carte.dto.FicheDetenuResponse;
import fr.episen.prisain.carte.service.CarteService;
import fr.episen.prisain.carte.service.RechercheInvalideException;
import fr.episen.prisain.carte.service.RessourceIntrouvableException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Carte", description = "US1 · Visualiser les détenus sur la carte du bâtiment")
@RestController
@RequestMapping("/api/carte")
public class CarteController {

    private final CarteService service;

    public CarteController(CarteService service) {
        this.service = service;
    }

    @Operation(summary = "Lister les étages du bâtiment, par numéro")
    @ApiResponse(responseCode = "200", description = "Liste des étages")
    @GetMapping("/etages")
    public List<EtageResponse> listerEtages() {
        return service.listerEtages();
    }

    @Operation(summary = "Afficher la carte d'un étage", description = "Plan, zones et marqueurs des détenus, filtrés par zone si zoneId est renseigné.")
    @ApiResponse(responseCode = "200", description = "Carte de l'étage")
    @ApiResponse(responseCode = "404", description = "Étage inconnu, ou zone absente de cet étage")
    @GetMapping("/etages/{etageId}")
    public CarteResponse carte(@PathVariable("etageId") Long etageId,
                               @RequestParam(name = "zoneId", required = false) Long zoneId) {
        return service.construireCarte(etageId, zoneId);
    }

    @Operation(summary = "Rechercher un détenu par nom, prénom ou numéro d'écrou")
    @ApiResponse(responseCode = "200", description = "Détenus correspondants, avec leur position s'ils sont affectés à une cellule")
    @ApiResponse(responseCode = "400", description = "Recherche de moins de 2 caractères")
    @GetMapping("/detenus")
    public List<DetenuResumeResponse> rechercher(@RequestParam(name = "q", defaultValue = "") String texte) {
        return service.rechercher(texte);
    }

    @Operation(summary = "Consulter la fiche d'un détenu")
    @ApiResponse(responseCode = "200", description = "Identité et localisation du détenu")
    @ApiResponse(responseCode = "404", description = "Aucun détenu avec ce numéro d'écrou")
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
