---
name: rules-fonctions-pures
description: Écrire la logique métier de PRI-SAIN V2 en fonctions pures dans rules/ (back et front) avec tests. À utiliser pour toute règle de décision : niveau d'alerte selon les seuils, bracelet disponible, transition d'état d'alerte, validation métier.
---

# Règles métier = fonctions pures testées

## Principe
Toute décision métier vit dans `rules/` sous forme de **fonction pure** : mêmes entrées, même sortie, aucun effet de bord. Pas d'accès base, pas d'appel HTTP, pas de `LocalDateTime.now()` / `Date.now()` (l'heure est passée en paramètre), pas d'état global.

## Back (Java)
- Classes `final` avec méthodes `static`, ou records/enums pour les résultats ; aucune annotation Spring.
- Exemples : `evaluerNiveauAlerte(mesure, seuils)` → `Optional<NiveauAlerte>`, `braceletEstDisponible(braceletId, associations)`, `transitionAlerteAutorisee(etatActuel, etatCible)`, `validerTraitementAlerte(utilisateur, note)`.
- Les seuils sont **passés en argument** (lus par le service depuis la base), jamais codés en dur.
- Tests JUnit : un test par règle et par cas limite (valeur pile sur le seuil, valeur absente, état invalide). Nommer les tests en langage métier.

## Front (TypeScript)
- Fichiers dans `src/rules/`, fonctions exportées sans dépendance React.
- Tests Vitest à côté (`*.test.ts`).

## Démarche
1. Écrire d'abord le test qui décrit la règle (cas nominal + limites).
2. Implémenter la fonction pure.
3. Le service appelle la règle ; le controller ne la connaît pas.
4. Lancer les tests avant de commiter.
