# US1 · Visualiser la carte : diagrammes d'analyse

En tant que gardien, je visualise les détenus sur une carte interactive du bâtiment (zoom et dézoom, filtres, recherche, fiche du détenu). Pas d'algorithme de détection dans cette US.

## DSS : diagramme de séquence système

Le gardien face au système vu comme une boîte noire : scénario nominal, scénarios alternatifs et exceptions.

```mermaid
sequenceDiagram
  actor G as Gardien
  participant S as :Système

  Note over G,S: Précondition : le gardien est authentifié

  G->>S: afficherCarte()
  loop pour chaque détenu de l'étage
    S->>S: récupérer la cellule d'affectation
    S->>S: placer le marqueur (positionX, positionY de la cellule)
  end
  alt au moins un détenu
    S-->>G: plan de l'étage + marqueurs des détenus
  else aucun détenu affecté
    S-->>G: plan vide + « aucun détenu »
  else exception : plan introuvable
    S-->>G: message d'erreur
  end

  G->>S: zoomer(niveau)
  S-->>G: vue agrandie ou réduite (bornée min / max)

  G->>S: filtrer(zone)
  S->>S: garder les détenus de la zone
  alt au moins un détenu
    S-->>G: marqueurs filtrés
  else aucun détenu dans la zone
    S-->>G: « aucun résultat »
  end

  G->>S: rechercher(nom ou numéro d'écrou)
  S->>S: chercher le détenu
  alt un seul détenu
    S-->>G: carte centrée sur le détenu
  else plusieurs détenus
    S-->>G: liste des détenus correspondants
    G->>S: choisirDetenu(numeroEcrou)
    S-->>G: carte centrée sur le détenu
  else aucun détenu
    S-->>G: « aucun détenu trouvé »
  end

  G->>S: consulterFiche(numeroEcrou)
  S->>S: charger identité, cellule, zone, bracelet
  alt détenu avec bracelet
    S-->>G: fiche complète du détenu
  else détenu sans bracelet
    S-->>G: fiche + « aucun bracelet associé »
  end
```

## DCM : diagramme de classes métier

Les entités du lexique et leurs associations, sans méthodes.

```mermaid
classDiagram
  direction LR
  class Batiment {
    nom
    adresse
  }
  class Etage {
    numero
    planUrl
  }
  class Zone {
    nom
    type
  }
  class Cellule {
    numero
    positionX
    positionY
  }
  class Detenu {
    numeroEcrou
    nom
    prenom
  }
  class Bracelet {
    numeroSerie
  }
  Batiment "1" *-- "1..*" Etage : comporte
  Etage "1" *-- "1..*" Zone : est découpé en
  Zone "1" *-- "1..*" Cellule : contient
  Cellule "1" -- "0..*" Detenu : est affecté à
  Detenu "0..1" -- "0..1" Bracelet : porte
```

## DCP : diagramme de classes participantes

Le gardien ne parle qu'aux dialogues, les dialogues qu'aux contrôleurs, et seuls les contrôleurs accèdent aux entités.

```mermaid
classDiagram
  direction LR
  class DlgCarte {
    <<dialogue>>
    etageAffiche
    niveauZoom
    marqueurs
  }
  class DlgFiltres {
    <<dialogue>>
    zoneChoisie
  }
  class DlgRecherche {
    <<dialogue>>
    texteSaisi
    resultats
  }
  class DlgFicheDetenu {
    <<dialogue>>
    detenuAffiche
  }
  class CtrlCarte {
    <<contrôle>>
    afficherCarte()
    recupererCellule(detenu)
    placerMarqueur(cellule)
    zoomer(niveau)
    filtrer(zone)
    garderDetenusZone(zone)
  }
  class CtrlRecherche {
    <<contrôle>>
    rechercher(texte)
    chercherDetenu(texte)
    choisirDetenu(numeroEcrou)
  }
  class CtrlFicheDetenu {
    <<contrôle>>
    consulterFiche(numeroEcrou)
    chargerFiche(numeroEcrou)
  }
  class Etage {
    <<entité>>
  }
  class Zone {
    <<entité>>
  }
  class Cellule {
    <<entité>>
  }
  class Detenu {
    <<entité>>
  }
  class Bracelet {
    <<entité>>
  }
  DlgCarte --> DlgFiltres
  DlgCarte --> DlgRecherche
  DlgCarte --> DlgFicheDetenu
  DlgCarte --> CtrlCarte
  DlgFiltres --> CtrlCarte
  DlgRecherche --> CtrlRecherche
  DlgFicheDetenu --> CtrlFicheDetenu
  CtrlCarte --> Etage
  CtrlCarte --> Zone
  CtrlCarte --> Cellule
  CtrlCarte --> Detenu
  CtrlRecherche --> Detenu
  CtrlFicheDetenu --> Detenu
  CtrlFicheDetenu --> Bracelet
  Etage "1" *-- "1..*" Zone
  Zone "1" *-- "1..*" Cellule
  Cellule "1" -- "0..*" Detenu
  Detenu "0..1" -- "0..1" Bracelet
```
