package fr.episen.prisain.detenu.service;

import fr.episen.prisain.detenu.dto.CreerDetenuRequest;
import fr.episen.prisain.detenu.dto.DetenuResponse;
import fr.episen.prisain.detenu.repository.Detenu;
import fr.episen.prisain.detenu.repository.DetenuRepository;
import fr.episen.prisain.detenu.rules.DetenuRules;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DetenuService {

    private final DetenuRepository detenus;

    public DetenuService(DetenuRepository detenus) {
        this.detenus = detenus;
    }

    @Transactional(readOnly = true)
    public List<DetenuResponse> lister() {
        return detenus.findAllByOrderByNomAscPrenomAsc().stream().map(DetenuService::versDto).toList();
    }

    @Transactional
    public DetenuResponse creer(CreerDetenuRequest demande) {
        String numeroEcrou = DetenuRules.normaliserNumeroEcrou(demande.numeroEcrou());
        if (detenus.existsByNumeroEcrou(numeroEcrou)) {
            throw new NumeroEcrouDejaUtiliseException(numeroEcrou);
        }
        try {
            Detenu detenu = new Detenu(demande.nom().strip(), demande.prenom().strip(), numeroEcrou);
            return versDto(detenus.saveAndFlush(detenu));
        } catch (DataIntegrityViolationException e) {
            // Deux créations simultanées : la contrainte d'unicité de la base a tranché.
            throw new NumeroEcrouDejaUtiliseException(numeroEcrou);
        }
    }

    private static DetenuResponse versDto(Detenu detenu) {
        return new DetenuResponse(detenu.getId(), detenu.getNom(), detenu.getPrenom(), detenu.getNumeroEcrou());
    }
}
