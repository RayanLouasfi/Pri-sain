package fr.episen.prisain.carte.rules;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarteRulesTest {

    private record Marqueur(String nom, Long zoneId) {
    }

    private final List<Marqueur> marqueurs = List.of(
            new Marqueur("Martin", 1L), new Marqueur("Bernard", 2L), new Marqueur("Petit", 1L));

    @Test
    void uneRechercheVideOuTropCourteEstInvalide() {
        assertFalse(CarteRules.rechercheValide(null));
        assertFalse(CarteRules.rechercheValide(""));
        assertFalse(CarteRules.rechercheValide("   "));
        assertFalse(CarteRules.rechercheValide(" m "));
    }

    @Test
    void uneRechercheDeDeuxCaracteresEstValide() {
        assertTrue(CarteRules.rechercheValide("ma"));
        assertTrue(CarteRules.rechercheValide("  EC-100 "));
    }

    @Test
    void sansZoneChoisieTousLesMarqueursSontGardes() {
        assertEquals(marqueurs, CarteRules.filtrerParZone(marqueurs, Marqueur::zoneId, null));
    }

    @Test
    void avecUneZoneSeulsSesMarqueursSontGardes() {
        assertEquals(List.of(new Marqueur("Martin", 1L), new Marqueur("Petit", 1L)),
                CarteRules.filtrerParZone(marqueurs, Marqueur::zoneId, 1L));
    }

    @Test
    void uneZoneSansDetenuDonneUneCarteVide() {
        assertTrue(CarteRules.filtrerParZone(marqueurs, Marqueur::zoneId, 3L).isEmpty());
    }
}
