---
name: architecture-couches
description: Architecture en couches de PRI-SAIN V2 (back Spring Boot et front React). À utiliser dès qu'on crée ou modifie un controller, service, repository, entité, DTO, page, composant, hook ou appel API.
---

# Architecture en couches

## Back (Java 25, Spring Boot 4, Maven, JPA)

`controller` → `service` → `rules` → `repository`

- **controller** : reçoit et renvoie uniquement des **DTO**, jamais d'entité JPA. Aucune logique métier. Valide les entrées, délègue au service. Les droits par rôle (GARDIEN, MEDECIN, ADMINISTRATEUR) sont déclarés ici ou via Spring Security.
- **service** : orchestre (transactions, appels aux repositories, journal d'audit). Appelle les `rules` pour décider.
- **rules** : logique métier en fonctions pures (voir `rules-fonctions-pures`). Aucune dépendance à Spring, JPA ou à l'horloge système.
- **repository** : accès aux données JPA uniquement.
- Entités JPA et DTO sont séparés ; un mapper explicite fait le passage.
- Schéma uniquement via Flyway (voir `migration-flyway`).

Paquets par domaine (ex. `detenu`, `bracelet`, `alerte`, `audit`, `compte`), chacun avec ses sous-paquets `controller`, `service`, `rules`, `repository`, `dto`.

## Front (React 19, TypeScript, Vite)

Dossiers : `pages/`, `components/`, `hooks/`, `api/`, `rules/`.

- **api/** : seuls appels HTTP, typés. Aucun `fetch` ailleurs.
- **hooks/** : TanStack Query (`useQuery`, `useMutation`) construits sur `api/`.
- **rules/** : fonctions pures (validation, libellés d'état, règles d'affichage), testées avec Vitest.
- **components/** : présentation, réutilisables, sans appel API direct.
- **pages/** : assemblent hooks et composants ; routes avec React Router.
- Style : Tailwind. Pas de logique métier dans les composants.

## Vérifications avant de rendre
- Aucun controller ne manipule une entité.
- Aucune règle métier dans un controller, un repository ou un composant.
- Les noms suivent le vocabulaire métier (`Detenu`, `Bracelet`, `Alerte`, `DossierMedical`, `Mesure`, `Seuil`).
