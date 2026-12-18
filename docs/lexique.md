# Lexique métier · PRI-SAIN

Le vocabulaire du domaine, le même pour toute l'équipe, pour les agents et pour le code : les noms de classes, de tables et de champs reprennent ces termes. Chaque entité porte ses règles métier.

> Les entités de la partie 1 sont décrites en détail pour la US1 (visualiser la carte). Celles de la partie 2 restent à compléter par leur responsable.

## 1. Entités de la US1 (carte)

### Bâtiment
- **Définition** : établissement pénitentiaire supervisé par le système et représenté par la carte.
- **Informations élémentaires** : `nom`, `adresse`.
- **Liens** : comporte un ou plusieurs **Étages**.

### Étage
- **Définition** : niveau du bâtiment. La carte affiche un étage à la fois, avec son plan.
- **Informations élémentaires** : `numero`, `planUrl` (image ou fond de carte de l'étage).
- **Informations calculées** : nombre de détenus présents, c'est-à-dire le nombre de détenus affectés aux cellules de ses zones.
- **Liens** : appartient à un **Bâtiment**, est découpé en une ou plusieurs **Zones**.

### Zone
- **Définition** : partie d'un étage (aile, quartier, cour, infirmerie). Sert de critère de filtre sur la carte.
- **Informations élémentaires** : `nom`, `type`.
- **Informations calculées** : nombre de détenus présents dans la zone.
- **Liens** : appartient à un **Étage**, contient une ou plusieurs **Cellules**.

### Cellule
- **Définition** : local d'une zone dans lequel un détenu est affecté. Sa position place le détenu sur le plan.
- **Informations élémentaires** : `numero`, `positionX`, `positionY` (coordonnées sur le plan de l'étage).
- **Liens** : appartient à une **Zone**, accueille zéro ou plusieurs **Détenus**.

### Détenu
- **Définition** : personne incarcérée suivie par le système.
- **Informations élémentaires** : `numeroEcrou`, `nom`, `prenom`.
- **Informations calculées** : localisation (sa cellule, puis sa zone et son étage) ; position sur la carte (`positionX`, `positionY` de sa cellule).
- **Liens** : est affecté à une **Cellule** ; porte au plus un **Bracelet**.
- **Règles** :
  - le numéro d'écrou est **unique** ;
  - la suppression d'un détenu exige une **confirmation**.

### Bracelet
- **Définition** : objet porté par un détenu, qui remonte sa fréquence cardiaque, sa SpO2 et son mouvement. Il est simulé dans le projet.
- **Informations élémentaires** : `numeroSerie`.
- **États** : `DISPONIBLE` (associé à aucun détenu), `ASSOCIE` (porté par un détenu).
- **Règles** :
  - le numéro de série est **unique** ;
  - l'association bracelet-détenu est **1 pour 1** ;
  - `DISPONIBLE` devient `ASSOCIE` quand on l'associe à un détenu, et redevient `DISPONIBLE` quand on le retire.
- **Liens** : porté par au plus un **Détenu**.

## 2. Autres entités du domaine (à compléter)

| Entité | Définition | Règles déjà connues |
|---|---|---|
| **Mesure** | Valeur relevée par un bracelet : fréquence cardiaque, SpO2, mouvement. | La température n'est pas mesurée par le bracelet. |
| **Seuil** | Valeur limite d'une mesure au-delà de laquelle une alerte est créée. | Configurable par l'administrateur, jamais codé en dur. |
| **Alerte** | Signal créé quand une mesure dépasse un seuil. | Niveaux `ATTENTION` et `CRITIQUE` ; états `A_TRAITER` → `EN_COURS` → `TRAITEE`, avec une note ; traiter une alerte exige l'identité de l'utilisateur. |
| **DossierMedical** | Informations médicales d'un détenu, dont la température saisie à la main. | Modifiable uniquement par le médecin ; données confidentielles. |
| **Utilisateur** / **Role** | Personne identifiée qui utilise le système : `GARDIEN`, `MEDECIN`, `ADMINISTRATEUR`. | Tout accès sensible est tracé. |
| **JournalAudit** | Trace de qui a fait quoi, et quand. | Jamais modifiable. |

## 3. Termes d'interface (US1)

| Terme | Définition |
|---|---|
| **Carte** | Plan interactif de l'étage (Leaflet) sur lequel les détenus sont représentés. |
| **Marqueur** | Symbole placé à la position d'un détenu, cliquable pour ouvrir sa fiche. |
| **Zoom / dézoom** | Agrandissement ou réduction de la vue, borné par un niveau minimum et un niveau maximum. |
| **Filtre** | Critère qui restreint les marqueurs affichés (étage, zone). |
| **Recherche** | Saisie d'un nom ou d'un numéro d'écrou pour localiser un détenu. |
| **Fiche détenu** | Panneau qui affiche l'identité du détenu, sa localisation et son bracelet. |

## Points à confirmer avec l'équipe

- Seuils globaux ou par détenu.
- Transitions d'alerte autorisées (retour en arrière, réouverture).
- Droits exacts de chaque rôle.
- Sort de l'historique quand on supprime un détenu.
