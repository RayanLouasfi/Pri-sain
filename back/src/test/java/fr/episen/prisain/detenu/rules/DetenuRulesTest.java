package fr.episen.prisain.detenu.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DetenuRulesTest {

    @Test
    void leNumeroDEcrouIgnoreLaCasseEtLesEspaces() {
        assertEquals("EC-001", DetenuRules.normaliserNumeroEcrou("  ec-001 "));
    }
}
