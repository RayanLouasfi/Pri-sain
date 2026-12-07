package fr.episen.prisain.detenu.service;

public class NumeroEcrouDejaUtiliseException extends RuntimeException {

    public NumeroEcrouDejaUtiliseException(String numeroEcrou) {
        super("Le numéro d'écrou " + numeroEcrou + " existe déjà.");
    }
}
