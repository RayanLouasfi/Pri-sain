package fr.episen.prisain.carte.dto;

/** Un détenu sur la carte, aux coordonnées de sa cellule. */
public record MarqueurResponse(String numeroEcrou, String nom, String prenom, double x, double y, Long zoneId) {
}
