package fr.episen.prisain.carte.rules;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class CarteRules {

    /** En dessous de ce nombre de caractères, une recherche renverrait presque tous les détenus. */
    public static final int TAILLE_MIN_RECHERCHE = 2;

    private CarteRules() {
    }

    /** Une recherche porte sur au moins {@value #TAILLE_MIN_RECHERCHE} caractères, espaces exclus. */
    public static boolean rechercheValide(String texte) {
        return texte != null && texte.strip().length() >= TAILLE_MIN_RECHERCHE;
    }

    /** Sans zone choisie, tous les éléments sont gardés ; sinon, seulement ceux de la zone. */
    public static <T> List<T> filtrerParZone(List<T> elements, Function<T, Long> zoneDe, Long zoneId) {
        if (zoneId == null) {
            return List.copyOf(elements);
        }
        return elements.stream().filter(e -> Objects.equals(zoneDe.apply(e), zoneId)).toList();
    }
}
