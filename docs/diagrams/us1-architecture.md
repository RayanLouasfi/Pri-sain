# US1 · Visualiser la carte : architecture

Une requête part de la page React, passe par l'API REST protégée par JWT, puis traverse les couches du backend sans en sauter aucune. Le code est rangé d'abord par fonctionnalité (`fr.episen.prisain.carte`), puis par couche, comme `detenu/`.

```mermaid
flowchart LR
  subgraph WEB["front/ · React 19 + TypeScript"]
    direction TB
    P["pages/<br/>CartePage"]
    CO["components/<br/>CarteLeaflet · FiltreZone<br/>BarreRecherche · FicheDetenu"]
    H["hooks/ (TanStack Query)<br/>useCarte · useRechercheDetenu<br/>useFicheDetenu"]
    A["api/<br/>carteApi.ts"]
    RF["rules/<br/>zoom.ts · recherche.ts"]
    P --> CO
    P --> H
    CO --> RF
    H --> A
  end

  subgraph API["back/ · Spring Boot 4 · fr.episen.prisain.carte"]
    direction TB
    SEC["security/<br/>JwtDecoder (clé publique RSA)"]
    CT["controller/<br/>CarteController"]
    SV["service/<br/>CarteService"]
    RU["rules/<br/>CarteRules"]
    RP["repository/<br/>EtageRepository · DetenuRepository"]
    SEC --> CT --> SV
    SV --> RU
    SV --> RP
  end

  A -- "HTTP · JSON<br/>Authorization: Bearer JWT" --> SEC
  RP --> DB[("PostgreSQL 17<br/>compte app_user_staging ou app_user_prod")]
```

## Endpoints de la US1

| Méthode | Route | Rôle | Réponses |
|---|---|---|---|
| GET | `/api/carte/etages/{etageId}?zoneId=` | Plan de l'étage + marqueurs (filtrés par zone si `zoneId`) | 200 `CarteResponse` · 401 · 404 |
| GET | `/api/carte/detenus?q=` | Recherche par nom ou numéro d'écrou | 200 liste de `DetenuResumeResponse` · 400 · 401 |
| GET | `/api/carte/detenus/{numeroEcrou}` | Fiche du détenu | 200 `FicheDetenuResponse` · 401 · 404 |

Le zoom et le dézoom sont gérés côté front par Leaflet (bornes `minZoom` / `maxZoom`) : aucun appel à l'API.
