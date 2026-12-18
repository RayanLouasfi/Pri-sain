package fr.episen.prisain.carte.service;

public class RechercheInvalideException extends RuntimeException {

    public RechercheInvalideException(int tailleMinimale) {
        super("La recherche doit contenir au moins " + tailleMinimale + " caractères.");
    }
}
