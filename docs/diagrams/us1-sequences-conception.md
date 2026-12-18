# US1 · Visualiser la carte : diagrammes de séquence de conception

Le DSS avec la boîte noire ouverte : chaque opération traverse le front, la sécurité, puis les couches du backend. Trait plein = appel, pointillés = réponse.

## 1. Afficher la carte (et filtrer par zone)

```mermaid
sequenceDiagram
  autonumber
  actor G as Gardien
  participant P as CartePage
  participant Q as useCarte
  participant A as carteApi
  participant S as Spring Security
  participant C as CarteController
  participant SV as CarteService
  participant R as CarteRules
  participant DB as Repositories + PostgreSQL

  G->>P: ouvre la carte (étage, zone facultative)
  P->>Q: useCarte(etageId, zoneId)
  Q->>A: getCarte(etageId, zoneId)
  A->>S: GET /api/carte/etages/{etageId}?zoneId= + JWT
  alt JWT absent, invalide ou expiré
    S-->>A: 401 Unauthorized
    A-->>P: erreur, retour au login
  else JWT valide
    S->>C: getCarte(etageId, zoneId)
    C->>SV: construireCarte(etageId, zoneId)
    SV->>DB: etageRepository.findById(etageId)
    alt étage introuvable
      DB-->>SV: vide
      SV-->>C: RessourceIntrouvableException
      C-->>A: 404 Not Found
      A-->>P: message d'erreur
    else étage trouvé
      DB-->>SV: Etage
      SV->>DB: detenuRepository.findByCelluleZoneEtageId(etageId)
      DB-->>SV: détenus de l'étage
      opt zoneId renseigné
        SV->>R: filtrerParZone(detenus, zoneId)
        R-->>SV: détenus de la zone
      end
      loop pour chaque détenu
        SV->>R: placerMarqueur(detenu)
        R-->>SV: MarqueurResponse (x, y de la cellule)
      end
      SV-->>C: CarteResponse
      C-->>A: 200 OK + CarteResponse
      A-->>Q: CarteResponse
      Q-->>P: données mises en cache
      alt aucun marqueur
        P-->>G: plan vide + « aucun détenu »
      else au moins un marqueur
        P-->>G: plan Leaflet + marqueurs
      end
    end
  end
  Note over G,C: Zoom et dézoom gérés par Leaflet (minZoom, maxZoom), sans appel à l'API
```

## 2. Rechercher un détenu

```mermaid
sequenceDiagram
  autonumber
  actor G as Gardien
  participant B as BarreRecherche
  participant Q as useRechercheDetenu
  participant A as carteApi
  participant C as CarteController
  participant SV as CarteService
  participant R as CarteRules
  participant DB as DetenuRepository + PostgreSQL

  G->>B: saisit un nom ou un numéro d'écrou
  B->>Q: useRechercheDetenu(q)
  Q->>A: rechercher(q)
  A->>C: GET /api/carte/detenus?q= + JWT (vérifié par Spring Security)
  C->>SV: rechercher(q)
  SV->>R: rechercheValide(q)
  alt saisie invalide (trop courte)
    R-->>SV: false
    SV-->>C: RequeteInvalideException
    C-->>A: 400 Bad Request
    A-->>B: message « saisie trop courte »
  else saisie valide
    R-->>SV: true
    SV->>DB: rechercher(q) sur nom, prénom, numéro d'écrou
    DB-->>SV: détenus trouvés
    SV-->>C: liste de DetenuResumeResponse
    C-->>A: 200 OK + liste
    A-->>Q: liste
    Q-->>B: résultats
    alt aucun détenu
      B-->>G: « aucun détenu trouvé »
    else un seul détenu
      B->>B: carte.flyTo(x, y)
      B-->>G: carte centrée sur le détenu
    else plusieurs détenus
      B-->>G: liste des résultats
      G->>B: choisit un détenu
      B->>B: carte.flyTo(x, y)
      B-->>G: carte centrée sur le détenu
    end
  end
```

## 3. Consulter la fiche d'un détenu

```mermaid
sequenceDiagram
  autonumber
  actor G as Gardien
  participant F as FicheDetenu
  participant Q as useFicheDetenu
  participant A as carteApi
  participant C as CarteController
  participant SV as CarteService
  participant DB as DetenuRepository + PostgreSQL

  G->>F: clique sur un marqueur
  F->>Q: useFicheDetenu(numeroEcrou)
  Q->>A: getFiche(numeroEcrou)
  A->>C: GET /api/carte/detenus/{numeroEcrou} + JWT (vérifié par Spring Security)
  C->>SV: chargerFiche(numeroEcrou)
  SV->>DB: findByNumeroEcrou(numeroEcrou)
  alt détenu introuvable
    DB-->>SV: vide
    SV-->>C: RessourceIntrouvableException
    C-->>A: 404 Not Found
    A-->>F: message d'erreur
  else détenu trouvé
    DB-->>SV: Detenu + Cellule + Zone + Etage + Bracelet
    SV-->>C: FicheDetenuResponse
    C-->>A: 200 OK + FicheDetenuResponse
    A-->>Q: fiche
    Q-->>F: fiche mise en cache
    alt bracelet associé
      F-->>G: fiche complète (identité, localisation, bracelet)
    else aucun bracelet
      F-->>G: fiche + « aucun bracelet associé »
    end
  end
```
