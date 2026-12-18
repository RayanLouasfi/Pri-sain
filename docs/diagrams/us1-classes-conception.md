# US1 · Visualiser la carte : diagramme de classes de conception (backend)

Le DCP traduit en classes Spring. Les dialogues deviennent des composants React (voir `us1-architecture.md`). Les contrôleurs du DCP sont regroupés dans un `CarteController`, qui délègue au `CarteService`. Les entités du DCM deviennent des entités JPA, et les échanges avec le front passent uniquement par des DTO (suffixe `Response`, comme dans `detenu/dto`). Les erreurs sont converties en `ProblemDetail` par des `@ExceptionHandler` du controller, comme dans `DetenuController`.

Rangement : `carte/controller`, `carte/service`, `carte/rules`, `carte/repository` (entités `Etage`, `Zone`, `Cellule` et leurs repositories), `carte/dto`. `Detenu` et `DetenuRepository` restent dans `detenu/` (partie de Rayan) ; `Bracelet` reste à créer par son responsable.

```mermaid
classDiagram
  direction LR

  class CarteController {
    <<RestController>>
    -carteService : CarteService
    +getCarte(etageId : Long, zoneId : Long) CarteResponse
    +rechercherDetenus(q : String) List~DetenuResumeResponse~
    +getFiche(numeroEcrou : String) FicheDetenuResponse
    +introuvable(e : RessourceIntrouvableException) ProblemDetail
    +requeteInvalide(e : RequeteInvalideException) ProblemDetail
  }

  class CarteService {
    <<Service>>
    -etageRepository : EtageRepository
    -detenuRepository : DetenuRepository
    +construireCarte(etageId : Long, zoneId : Long) CarteResponse
    +rechercher(q : String) List~DetenuResumeResponse~
    +chargerFiche(numeroEcrou : String) FicheDetenuResponse
  }

  class CarteRules {
    <<rules>>
    +placerMarqueur(d : Detenu)$ MarqueurResponse
    +filtrerParZone(detenus : List~Detenu~, zoneId : Long)$ List~Detenu~
    +rechercheValide(q : String)$ boolean
  }

  class EtageRepository {
    <<Repository>>
    +findById(id : Long) Optional~Etage~
  }

  class DetenuRepository {
    <<Repository>>
    +findByCelluleZoneEtageId(etageId : Long) List~Detenu~
    +rechercher(q : String) List~Detenu~
    +findByNumeroEcrou(n : String) Optional~Detenu~
  }

  class Etage {
    <<Entity>>
    -id : Long
    -numero : int
    -planUrl : String
  }
  class Zone {
    <<Entity>>
    -id : Long
    -nom : String
    -type : String
  }
  class Cellule {
    <<Entity>>
    -id : Long
    -numero : String
    -positionX : double
    -positionY : double
  }
  class Detenu {
    <<Entity>>
    -id : Long
    -numeroEcrou : String
    -nom : String
    -prenom : String
  }
  class Bracelet {
    <<Entity>>
    -id : Long
    -numeroSerie : String
  }

  class CarteResponse {
    <<record>>
    etageId : Long
    numero : int
    planUrl : String
    marqueurs : List~MarqueurResponse~
  }
  class MarqueurResponse {
    <<record>>
    numeroEcrou : String
    nom : String
    prenom : String
    x : double
    y : double
    zoneId : Long
  }
  class DetenuResumeResponse {
    <<record>>
    numeroEcrou : String
    nom : String
    prenom : String
    etageId : Long
    x : double
    y : double
  }
  class FicheDetenuResponse {
    <<record>>
    numeroEcrou : String
    nom : String
    prenom : String
    cellule : String
    zone : String
    etage : int
    braceletNumeroSerie : String
  }

  CarteController --> CarteService
  CarteService --> CarteRules
  CarteService --> EtageRepository
  CarteService --> DetenuRepository
  CarteController ..> CarteResponse
  CarteController ..> DetenuResumeResponse
  CarteController ..> FicheDetenuResponse
  CarteResponse *-- MarqueurResponse
  EtageRepository ..> Etage
  DetenuRepository ..> Detenu

  Etage "1" *-- "1..*" Zone
  Zone "1" *-- "1..*" Cellule
  Cellule "1" -- "0..*" Detenu
  Detenu "1" -- "0..1" Bracelet
```

## Correspondance avec le DCP

| DCP | Conception |
|---|---|
| DlgCarte, DlgFiltres, DlgRecherche, DlgFicheDetenu | `CartePage`, `FiltreZone`, `BarreRecherche`, `FicheDetenu` (React) |
| CtrlCarte, CtrlRecherche, CtrlFicheDetenu | `CarteController` + `CarteService` (un endpoint par opération) |
| afficherCarte, filtrer | `GET /api/carte/etages/{etageId}?zoneId=` |
| rechercher, choisirDetenu | `GET /api/carte/detenus?q=` (le choix se fait côté front) |
| consulterFiche | `GET /api/carte/detenus/{numeroEcrou}` |
| zoomer | Leaflet, côté front uniquement |
| Etage, Zone, Cellule, Detenu, Bracelet | Entités JPA, tables créées par Flyway (migration V2) |
