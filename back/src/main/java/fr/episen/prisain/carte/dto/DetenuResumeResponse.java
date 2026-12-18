package fr.episen.prisain.carte.dto;

/** Résultat de recherche. Étage et coordonnées sont absents pour un détenu affecté à aucune cellule. */
public record DetenuResumeResponse(String numeroEcrou, String nom, String prenom,
                                   Long etageId, Double x, Double y) {
}
