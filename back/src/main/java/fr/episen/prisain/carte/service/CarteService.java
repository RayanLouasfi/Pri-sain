package fr.episen.prisain.carte.service;

import fr.episen.prisain.carte.dto.CarteResponse;
import fr.episen.prisain.carte.dto.DetenuResumeResponse;
import fr.episen.prisain.carte.dto.EtageResponse;
import fr.episen.prisain.carte.dto.FicheDetenuResponse;
import fr.episen.prisain.carte.dto.MarqueurResponse;
import fr.episen.prisain.carte.dto.ZoneResponse;
import fr.episen.prisain.carte.repository.Cellule;
import fr.episen.prisain.carte.repository.DetenuCarteRepository;
import fr.episen.prisain.carte.repository.Etage;
import fr.episen.prisain.carte.repository.EtageRepository;
import fr.episen.prisain.carte.repository.Zone;
import fr.episen.prisain.carte.repository.ZoneRepository;
import fr.episen.prisain.carte.rules.CarteRules;
import fr.episen.prisain.detenu.repository.Detenu;
import fr.episen.prisain.detenu.rules.DetenuRules;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CarteService {

    private final EtageRepository etages;
    private final ZoneRepository zones;
    private final DetenuCarteRepository detenus;

    public CarteService(EtageRepository etages, ZoneRepository zones, DetenuCarteRepository detenus) {
        this.etages = etages;
        this.zones = zones;
        this.detenus = detenus;
    }

    @Transactional(readOnly = true)
    public List<EtageResponse> listerEtages() {
        return etages.findAllByOrderByNumeroAsc().stream()
                .map(e -> new EtageResponse(e.getId(), e.getNumero()))
                .toList();
    }

    /** Afficher la carte d'un étage, filtrée par zone si une zone est choisie (DSS : afficherCarte, filtrer). */
    @Transactional(readOnly = true)
    public CarteResponse construireCarte(Long etageId, Long zoneId) {
        Etage etage = etages.findById(etageId)
                .orElseThrow(() -> new RessourceIntrouvableException("L'étage " + etageId + " n'existe pas."));
        List<Zone> zonesEtage = zones.findAllByEtageIdOrderByNomAsc(etageId);
        if (zoneId != null && zonesEtage.stream().noneMatch(z -> z.getId().equals(zoneId))) {
            throw new RessourceIntrouvableException(
                    "La zone " + zoneId + " n'existe pas sur l'étage " + etage.getNumero() + ".");
        }
        List<Detenu> places = CarteRules.filtrerParZone(
                detenus.findPlacesSurEtage(etageId), d -> d.getCellule().getZone().getId(), zoneId);
        return new CarteResponse(etage.getId(), etage.getNumero(), etage.getPlanUrl(),
                zonesEtage.stream().map(z -> new ZoneResponse(z.getId(), z.getNom(), z.getType())).toList(),
                places.stream().map(CarteService::versMarqueur).toList());
    }

    /** Rechercher un détenu par nom, prénom ou numéro d'écrou (DSS : rechercher). */
    @Transactional(readOnly = true)
    public List<DetenuResumeResponse> rechercher(String texte) {
        if (!CarteRules.rechercheValide(texte)) {
            throw new RechercheInvalideException(CarteRules.TAILLE_MIN_RECHERCHE);
        }
        return detenus.rechercher(texte.strip()).stream().map(CarteService::versResume).toList();
    }

    /** Consulter la fiche d'un détenu (DSS : consulterFiche). */
    @Transactional(readOnly = true)
    public FicheDetenuResponse chargerFiche(String numeroEcrou) {
        String numero = DetenuRules.normaliserNumeroEcrou(numeroEcrou);
        Detenu detenu = detenus.findFicheParNumeroEcrou(numero)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Aucun détenu n'a le numéro d'écrou " + numero + "."));
        Cellule cellule = detenu.getCellule();
        if (cellule == null) {
            return new FicheDetenuResponse(detenu.getNumeroEcrou(), detenu.getNom(), detenu.getPrenom(),
                    null, null, null, null, null, null);
        }
        Zone zone = cellule.getZone();
        Etage etage = zone.getEtage();
        return new FicheDetenuResponse(detenu.getNumeroEcrou(), detenu.getNom(), detenu.getPrenom(),
                etage.getId(), etage.getNumero(), zone.getNom(), cellule.getNumero(),
                cellule.getPositionX(), cellule.getPositionY());
    }

    private static MarqueurResponse versMarqueur(Detenu detenu) {
        Cellule cellule = detenu.getCellule();
        return new MarqueurResponse(detenu.getNumeroEcrou(), detenu.getNom(), detenu.getPrenom(),
                cellule.getPositionX(), cellule.getPositionY(), cellule.getZone().getId());
    }

    private static DetenuResumeResponse versResume(Detenu detenu) {
        Cellule cellule = detenu.getCellule();
        if (cellule == null) {
            return new DetenuResumeResponse(detenu.getNumeroEcrou(), detenu.getNom(), detenu.getPrenom(),
                    null, null, null);
        }
        return new DetenuResumeResponse(detenu.getNumeroEcrou(), detenu.getNom(), detenu.getPrenom(),
                cellule.getZone().getEtage().getId(), cellule.getPositionX(), cellule.getPositionY());
    }
}
