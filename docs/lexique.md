# Lexique métier · PRI-SAIN

Le vocabulaire du domaine, le même pour toute l'équipe, pour les agents et pour le code : les noms de classes, de tables et de champs reprennent ces termes. Chaque entité porte ses règles métier.

> La partie 1 décrit les entités de la US1 (visualiser la carte). La partie 2 décrit la surveillance de santé : mesures, seuils, alertes, dossier et audit.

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

## 2. Entités de la surveillance de santé

### Utilisateur et Rôle
- **Définition** : personne identifiée qui utilise le système. Rôles : `GARDIEN`, `MEDECIN`, `ADMINISTRATEUR`.
- **Informations élémentaires** : `identifiant` (unique), `nom`, `role`, `actif`.
- **Règles** :
  - un utilisateur n'est jamais supprimé, il est désactivé (le journal d'audit reste lisible) ;
  - toute action sensible exige un utilisateur identifié.

### Seuil
- **Définition** : valeur limite d'une mesure au-delà de laquelle un niveau d'alerte est atteint. Configurable par l'administrateur.
- **Valeurs de départ** :

| Seuil | Dépassement si | Valeur |
|---|---|---|
| FC `ATTENTION` | FC > seuil | 100 bpm |
| FC `CRITIQUE` | FC > seuil | 130 bpm |
| SpO2 `ATTENTION` | SpO2 < seuil | 95 % |
| SpO2 `CRITIQUE` | SpO2 < seuil | 90 % |

- **Règles** :
  - **R-SEU-1** jamais codés en dur ;
  - **R-SEU-2** cohérence : `FC_attention < FC_critique` et `SpO2_attention > SpO2_critique`, sinon la saisie est refusée ;
  - **R-SEU-3** toute modification est tracée dans le journal d'audit.

### Mesure
- **Définition** : valeurs envoyées par un bracelet à un instant donné.
- **Informations élémentaires** : `dateHeure`, `frequenceCardiaque` (bpm), `spo2` (%), `mouvement` (`ACTIF` ou `IMMOBILE`).
- **Règles** :
  - **R-MES-1** valide si `0 ≤ FC ≤ 250` et `0 ≤ SpO2 ≤ 100`, sinon rejetée et signalée (ni stockée, ni analysée) ;
  - **R-MES-2** rattachée au détenu qui porte le bracelet au moment de la mesure ;
  - **R-MES-3** la température n'est pas mesurée par le bracelet ;
  - **R-MES-4** les mesures viennent uniquement d'un fichier d'injection, dont la colonne `temps_s` donne le rythme.

### Fichier d'injection
- **Définition** : fichier CSV d'un scénario de test, rejoué par le simulateur. Ligne : `temps_s;bracelet;fc;spo2;mouvement`.
- **Règles** :
  - **R-INJ-1** la simulation des bracelets se fait uniquement par fichier d'injection ;
  - **R-INJ-2** une mesure injectée suit le même chemin qu'une mesure normale ;
  - **R-INJ-3** chaque fichier a un résultat attendu (ex. `normal.csv` : aucune alerte ; `pic_isole.csv` : aucune alerte ; `desaturation.csv` : `DESATURATION`).

### Niveau d'alerte
- **Définition** : état de santé calculé, `NORMAL` < `ATTENTION` < `CRITIQUE`.
- **Règles** (valeurs N, K, 10 min et 50 bpm à valider) :
  - **R-NIV-1** niveau d'une mesure : `CRITIQUE` si `FC > FC_critique` ou `SpO2 < SpO2_critique` ; sinon `ATTENTION` si `FC > FC_attention` ou `SpO2 < SpO2_attention` ; sinon `NORMAL` ;
  - **R-NIV-2** dépassement maintenu : alerte seulement si le dépassement dure **N = 3** mesures de suite (niveau = le moins grave des N) ;
  - **R-NIV-3** tendance : FC en hausse sur les **K = 3** dernières mesures, le niveau monte d'un cran (max `CRITIQUE`) ;
  - **R-NIV-4** immobilité : immobile depuis plus de **10 min** et FC < **50** donne `ATTENTION` ;
  - **R-NIV-5** niveau final d'un détenu = le plus grave de R-NIV-2, 3 et 4.

### Alerte
- **Définition** : signal créé quand le niveau d'un détenu n'est pas `NORMAL`.
- **Informations élémentaires** : `dateHeure`, `type` (`TACHYCARDIE`, `DESATURATION`, `IMMOBILITE`), `niveau`, `cause` (`SEUIL_MAINTENU`, `TENDANCE`, `IMMOBILITE`), `valeurDeclenchante`, `active`.
- **Règles** :
  - **R-ALE-1** pas de doublon : tant qu'une alerte est active pour un détenu, aucune alerte de même type et même niveau n'est recréée ;
  - **R-ALE-2** une nouvelle alerte est envoyée en temps réel aux gardiens connectés ;
  - le traitement (`A_TRAITER` → `EN_COURS` → `TRAITEE`, avec une note) exige l'identité de l'utilisateur.

### Dossier médical
- **Définition** : informations médicales d'un détenu : antécédents, traitements, température, notes.
- **Règles** :
  - **R-DOS-1** seul le médecin peut le modifier ;
  - **R-DOS-2** la température est saisie à la main par le médecin ;
  - **R-DOS-3** chaque consultation et chaque modification est tracée.

### Journal d'audit
- **Définition** : trace de qui a fait quoi, et quand, sur quel objet.
- **Règles** :
  - **R-AUD-1** jamais modifié ni supprimé ;
  - **R-AUD-2** les données de santé sont confidentielles, tout accès sensible est tracé.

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

- Seuils globaux ou par détenu (globaux pour l'instant).
- Valeurs de N, K, 10 min et FC 50 (R-NIV-2 à R-NIV-4).
- Transitions d'alerte autorisées (retour en arrière, réouverture).
- Droits exacts de chaque rôle.
- Sort de l'historique quand on supprime un détenu.
