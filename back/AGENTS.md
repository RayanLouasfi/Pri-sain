# AGENTS.md · back/ (API Spring Boot)

Complète le `AGENTS.md` de la racine.

## Contexte
API REST en Java 25, Spring Boot 4, JPA, Flyway, PostgreSQL 17. Le backend n'expose que du JSON ; tout l'affichage est fait par le front React.

## Commandes
| Action | Commande |
|---|---|
| Tests (H2 en mémoire, sans Docker) | `./mvnw verify` |
| Lancer en local (base Docker démarrée) | `./mvnw spring-boot:run` |
| Autre port | `SERVER_PORT=8090 ./mvnw spring-boot:run` |
| État des migrations sur une base | `FLYWAY_URL=... FLYWAY_USER=... FLYWAY_PASSWORD=... ./mvnw flyway:info` |
| Générer une migration depuis les entités (Docker démarré) | `./generer-migration.sh <description>` |

## Conventions
- **Rangement par fonctionnalité, puis par couche** : `fr.episen.prisain.<fonctionnalite>.{controller,service,rules,repository,dto}`. Exemple de référence : `detenu/`.
- **Couches** : `controller` → `service` → `rules` → `repository`. On ne saute jamais de couche, on ne remonte jamais (skill `architecture-couches`).
- **controller** : uniquement des DTO (suffixe `Request` / `Response`, en `record`), validation avec `@Valid`, erreurs renvoyées en `ProblemDetail`. Aucune logique métier.
- **service** : transactions, appels aux repositories, journal d'audit ; appelle les `rules` pour décider.
- **rules** : fonctions pures (`final`, méthodes `static`), sans Spring, sans base, sans horloge système ; un test JUnit par règle et par cas limite (skill `rules-fonctions-pures`).
- **repository** : Spring Data JPA uniquement. Les entités JPA vivent dans le paquet `repository` de leur fonctionnalité.
- **Schéma** : uniquement par Flyway, `V<n>__<description>.sql` dans `src/main/resources/db/migration/` ; `ddl-auto: validate` (skills `migration-flyway` et `ecrire-migration`).
- **Contrat d'API** : toute route ajoutée ou modifiée met à jour `docs/openapi.json` (skill `maj-openapi`).
- Tests : un test d'API par endpoint (codes 2xx et erreurs), nommés en langage métier.

## Limites
- Aucun identifiant de base ni clé dans `application.yml` : uniquement des variables d'environnement (`PRISAIN_DB_URL`, `PRISAIN_DB_USER`, `PRISAIN_DB_PASSWORD`...).
- Le compte applicatif (`app_user_<env>`) ne fait que lire et écrire les données ; les migrations (DDL) passent par `migration_user_<env>`, lancées par Jenkins.
- Ne jamais renvoyer une entité JPA, un mot de passe ou une donnée de santé non nécessaire dans un DTO.
- Ne pas logguer de données de santé ni de secrets.
