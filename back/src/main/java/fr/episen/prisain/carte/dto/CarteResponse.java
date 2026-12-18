package fr.episen.prisain.carte.dto;

import java.util.List;

/** Le plan d'un étage, ses zones (pour le filtre) et les marqueurs des détenus. */
public record CarteResponse(Long etageId, int numero, String planUrl,
                            List<ZoneResponse> zones, List<MarqueurResponse> marqueurs) {
}
