---
name: regles-metier
description: Vocabulaire et règles métier de PRI-SAIN V2 (détenus, bracelets, mesures, alertes, seuils, dossier médical, rôles). À utiliser pour nommer le code, écrire une règle, un test ou une migration, ou vérifier qu'une fonctionnalité respecte le domaine.
---

# Règles métier PRI-SAIN V2

Application de surveillance pénitentiaire. Un bracelet (simulé) remonte fréquence cardiaque, SpO2 et mouvement. Quand une valeur dépasse un seuil, une alerte est créée et le personnel la traite. L'outil complète les rondes humaines, il ne les remplace pas.

## Acteurs et rôles
Gardien, Médecin, Administrateur (tous « Utilisateur identifié »). Le Bracelet (simulateur) est un acteur système.

## Vocabulaire
`Detenu`, `Bracelet`, `Mesure`, `Alerte`, `Seuil`, `DossierMedical`, `Utilisateur`, `Role`, `JournalAudit`. Noms de statuts et niveaux en MAJUSCULES.

## Règles
- **Température** : NON mesurée par le bracelet. Saisie manuellement par le médecin dans le dossier médical.
- **Dossier médical** : modifiable uniquement par le médecin.
- **Bracelet** : disponible s'il n'est associé à aucun détenu. Association bracelet-détenu 1 pour 1.
- **Unicité** : n° de série du bracelet et n° d'écrou du détenu.
- **Suppression d'un détenu** : confirmation obligatoire.
- **Alerte** : états `A_TRAITER` → `EN_COURS` → `TRAITEE`, avec une note. Traiter une alerte exige l'identité de l'utilisateur.
- **Niveaux d'alerte** : `ATTENTION` et `CRITIQUE`.
- **Seuils** : configurables par l'administrateur, jamais codés en dur (ni dans le back, ni dans le front, ni dans les tests de production).
- **Audit** : qui, quoi, quand ; jamais modifiable (voir `audit-confidentialite`).
- **Confidentialité** : les données de santé sont confidentielles, tout accès sensible est tracé.

## Points à confirmer avec l'équipe (ne pas deviner)
Seuils globaux ou par détenu, transitions d'alerte autorisées (retour en arrière, réouverture), droits exacts par rôle, sort de l'historique à la suppression d'un détenu.
