package fr.episen.prisain.carte.dto;

/** Fiche d'un détenu : identité et localisation (absente s'il n'est affecté à aucune cellule). */
public record FicheDetenuResponse(String numeroEcrou, String nom, String prenom,
                                  Long etageId, Integer etage, String zone, String cellule,
                                  Double x, Double y) {
}
