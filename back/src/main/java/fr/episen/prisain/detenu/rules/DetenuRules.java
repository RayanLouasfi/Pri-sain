package fr.episen.prisain.detenu.rules;

import java.util.Locale;

public final class DetenuRules {

    private DetenuRules() {
    }

    /** Deux saisies qui ne diffèrent que par la casse ou les espaces désignent le même numéro d'écrou. */
    public static String normaliserNumeroEcrou(String numeroEcrou) {
        return numeroEcrou.strip().toUpperCase(Locale.ROOT);
    }
}
