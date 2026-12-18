package fr.episen.prisain.carte.controller;

import fr.episen.prisain.carte.repository.Batiment;
import fr.episen.prisain.carte.repository.BatimentRepository;
import fr.episen.prisain.carte.repository.Cellule;
import fr.episen.prisain.carte.repository.CelluleRepository;
import fr.episen.prisain.carte.repository.DetenuCarteRepository;
import fr.episen.prisain.carte.repository.Etage;
import fr.episen.prisain.carte.repository.EtageRepository;
import fr.episen.prisain.carte.repository.Zone;
import fr.episen.prisain.carte.repository.ZoneRepository;
import fr.episen.prisain.detenu.repository.Detenu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** US1 · De l'API jusqu'à la base, sur une base H2 en mémoire dédiée à la carte. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:carte;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class CarteApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private BatimentRepository batiments;
    @Autowired
    private EtageRepository etages;
    @Autowired
    private ZoneRepository zones;
    @Autowired
    private CelluleRepository cellules;
    @Autowired
    private DetenuCarteRepository detenus;

    private Long etage1;
    private Long etage2;
    private Long aileA;

    /** Étage 1 : Martin en cellule A-101 (aile A), Bernard à l'infirmerie. Étage 2 : vide. Petit : sans cellule. */
    @BeforeEach
    void preparerLeBatiment() {
        detenus.deleteAll();
        cellules.deleteAll();
        zones.deleteAll();
        etages.deleteAll();
        batiments.deleteAll();

        Batiment batiment = batiments.save(new Batiment("Centre de test", null));
        Etage premier = etages.save(new Etage(batiment, 1, "/plans/etage-1.svg"));
        Etage second = etages.save(new Etage(batiment, 2, "/plans/etage-2.svg"));
        Zone aile = zones.save(new Zone(premier, "Aile A", "AILE"));
        Zone infirmerie = zones.save(new Zone(premier, "Infirmerie", "INFIRMERIE"));
        Cellule a101 = cellules.save(new Cellule(aile, "A-101", 120, 80));
        Cellule i01 = cellules.save(new Cellule(infirmerie, "I-01", 400, 300));

        Detenu martin = new Detenu("Martin", "Jean", "EC-100");
        martin.affecter(a101);
        detenus.save(martin);
        Detenu bernard = new Detenu("Bernard", "Paul", "EC-200");
        bernard.affecter(i01);
        detenus.save(bernard);
        detenus.save(new Detenu("Petit", "Luc", "EC-300"));

        etage1 = premier.getId();
        etage2 = second.getId();
        aileA = aile.getId();
    }

    @Test
    void lesEtagesSontListesDansLOrdre() throws Exception {
        mvc.perform(get("/api/carte/etages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].numero").value(1));
    }

    @Test
    void laCarteDUnEtagePlaceChaqueDetenuSurSaCellule() throws Exception {
        mvc.perform(get("/api/carte/etages/" + etage1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planUrl").value("/plans/etage-1.svg"))
                .andExpect(jsonPath("$.zones.length()").value(2))
                .andExpect(jsonPath("$.marqueurs.length()").value(2))
                .andExpect(jsonPath("$.marqueurs[0].nom").value("Bernard"))
                .andExpect(jsonPath("$.marqueurs[0].x").value(400.0))
                .andExpect(jsonPath("$.marqueurs[1].numeroEcrou").value("EC-100"))
                .andExpect(jsonPath("$.marqueurs[1].y").value(80.0));
    }

    @Test
    void leFiltreParZoneNeGardeQueLesDetenusDeLaZone() throws Exception {
        mvc.perform(get("/api/carte/etages/" + etage1).param("zoneId", aileA.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marqueurs.length()").value(1))
                .andExpect(jsonPath("$.marqueurs[0].numeroEcrou").value("EC-100"));
    }

    @Test
    void unEtageSansDetenuAfficheUnPlanSansMarqueur() throws Exception {
        mvc.perform(get("/api/carte/etages/" + etage2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marqueurs.length()").value(0));
    }

    @Test
    void unEtageOuUneZoneInconnusSontIntrouvables() throws Exception {
        mvc.perform(get("/api/carte/etages/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("L'étage 999999 n'existe pas."));
        mvc.perform(get("/api/carte/etages/" + etage2).param("zoneId", aileA.toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    void laRechercheTrouveUnDetenuParNomOuNumeroDEcrou() throws Exception {
        mvc.perform(get("/api/carte/detenus").param("q", "mart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Martin"))
                .andExpect(jsonPath("$[0].etageId").value(etage1.intValue()));
        mvc.perform(get("/api/carte/detenus").param("q", "ec-2"))
                .andExpect(jsonPath("$[0].nom").value("Bernard"));
    }

    @Test
    void unDetenuSansCelluleEstTrouveSansPosition() throws Exception {
        mvc.perform(get("/api/carte/detenus").param("q", "petit"))
                .andExpect(jsonPath("$[0].numeroEcrou").value("EC-300"))
                .andExpect(jsonPath("$[0].etageId").isEmpty());
    }

    @Test
    void uneRechercheTropCourteEstRefusee() throws Exception {
        mvc.perform(get("/api/carte/detenus").param("q", "m"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void laFicheDonneLaLocalisationDuDetenu() throws Exception {
        mvc.perform(get("/api/carte/detenus/ec-100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Martin"))
                .andExpect(jsonPath("$.etage").value(1))
                .andExpect(jsonPath("$.zone").value("Aile A"))
                .andExpect(jsonPath("$.cellule").value("A-101"));
    }

    @Test
    void laFicheDUnDetenuSansCelluleNaPasDeLocalisation() throws Exception {
        mvc.perform(get("/api/carte/detenus/EC-300"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zone").isEmpty());
    }

    @Test
    void laFicheDUnDetenuInconnuEstIntrouvable() throws Exception {
        mvc.perform(get("/api/carte/detenus/EC-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Aucun détenu n'a le numéro d'écrou EC-999."));
    }
}
