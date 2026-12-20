# Décisions d'architecture (ADR)

Chaque décision structurante du projet, avec son contexte, ses alternatives et ses conséquences. Un ADR n'est jamais effacé : une décision qui change donne un nouvel ADR, et l'ancien passe en « Remplacée par ». Modèle et règles : skill `rediger-adr`.

## ADR-001 · Monorepo front et back

- **Date** : 2026-12-11
- **Statut** : Acceptée
- **Contexte** : une équipe de deux, un front React et une API Spring Boot qui évoluent ensemble user story par user story, un seul pipeline Jenkins demandé.
- **Décision** : un seul dépôt GitHub avec `back/`, `front/` et le `Jenkinsfile` à la racine. Chaque dossier garde ses outils (Maven, npm).
- **Alternatives écartées** : deux dépôts séparés (deux pipelines, des PR à synchroniser pour une même story).
- **Conséquences** : une story = une branche = une PR qui contient le back et le front ; Jenkins construit et teste les deux à chaque build.

## ADR-002 · Code rangé par fonctionnalité puis par couche

- **Date** : 2026-12-11
- **Statut** : Acceptée
- **Contexte** : les règles métier doivent vivre à un seul endroit, testées sans Spring ni base.
- **Décision** :
  - back : `fr.episen.prisain.<fonctionnalite>.{controller,service,rules,repository,dto}`, couches `controller` → `service` → `rules` → `repository`, logique métier en fonctions pures dans `rules/` ;
  - front : `pages/`, `components/`, `hooks/`, `api/`, `rules/`.
- **Alternatives écartées** : un rangement uniquement par couche (`controllers/`, `services/`...), où une fonctionnalité est éclatée dans tout le projet.
- **Conséquences** : chaque fonctionnalité (`detenu/`, `carte/`...) est autonome et lisible ; les règles se testent en JUnit et Vitest simples.

## ADR-003 · Migrations Flyway lancées par Jenkins avec un compte dédié

- **Date** : 2026-12-18
- **Statut** : Acceptée
- **Contexte** : jusqu'ici, Flyway s'appliquait au démarrage du back, donc avec un compte qui a aussi les droits de modifier le schéma. Le moindre privilège demande de séparer les droits de structure (DDL) et de données (DQL, DML).
- **Décision** :
  - deux comptes par environnement : `migration_user_<env>` (DDL) et `app_user_<env>` (lecture et écriture des données), où `<env>` vaut `staging` ou `prod` (par exemple `app_user_staging`). Les comptes PostgreSQL étant communs à tout le serveur `prisain-db`, le suffixe distingue les deux environnements ;
  - sur `main` (staging) et sur un tag validé (production), Jenkins lance `./mvnw flyway:migrate` avec `migration_user_<env>`, **avant** de déployer le back ;
  - sur les VM, le back tourne avec `app_user_<env>` et `PRISAIN_FLYWAY_AU_DEMARRAGE=false` ; en local et dans les tests, Flyway reste appliqué au démarrage.
- **Alternatives écartées** :
  - garder Flyway au démarrage : le compte applicatif garderait les droits DDL ;
  - lancer les migrations depuis la VM back par SSH : le mot de passe de `migration_user_<env>` se retrouverait sur une VM applicative.
- **Conséquences** :
  - credentials Jenkins à créer : `prisain-db-url-<env>` (Secret text) et `prisain-db-migration-<env>` (Username with password), pour `staging` et `prod` ;
  - comptes à créer sur `prisain-db` et accès de `migration_user_<env>` depuis la VM Jenkins à ouvrir (`pg_hba.conf`, pare-feu) ;
  - `app_user_<env>` reçoit des droits par défaut sur les tables et séquences créées par `migration_user_<env>` (`ALTER DEFAULT PRIVILEGES FOR ROLE migration_user_<env> IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO app_user_<env>`, et `GRANT USAGE, SELECT ON SEQUENCES TO app_user_<env>`), à exécuter dans chaque base, sinon le back obtient « permission denied » sur toute nouvelle table ;
  - `/etc/prisain/<env>.env` à mettre à jour sur les VM back (`app_user_<env>`, `PRISAIN_FLYWAY_AU_DEMARRAGE=false`) ;
  - tant que ces étapes ne sont pas faites, l'étape « Migrations staging » échoue : fusionner après leur mise en place.

## ADR-004 · Leaflet pour la carte du bâtiment

- **Date** : 2026-12-18
- **Statut** : Acceptée
- **Contexte** : la US1 demande une carte interactive du bâtiment (zoom et dézoom, marqueurs des détenus, filtres, recherche). Des prototypes ont été faits en 2D avec Leaflet et en 3D avec MapLibre.
- **Décision** : Leaflet, en mode plan d'image (`CRS.Simple`) : le plan de l'étage est une image, et chaque détenu est placé aux coordonnées (`positionX`, `positionY`) de sa cellule.
- **Alternatives écartées** : MapLibre en 3D (plus lourd, inutile pour un plan d'étage) ; un canvas dessiné à la main (zoom, marqueurs et événements à réécrire).
- **Conséquences** : le zoom et le dézoom sont gérés côté front, bornés par `minZoom` et `maxZoom`, sans appel à l'API ; les cellules portent leurs coordonnées sur le plan (migration de la US1).

## ADR-005 · Contrat d'API généré par springdoc et versionné dans docs/openapi.json

- **Date** : 2026-12-18
- **Statut** : Acceptée
- **Contexte** : l'API doit être spécifiée en OpenAPI, avec un `openapi.json` versionné ; le front s'appuie sur ce contrat pour typer `src/api/`.
- **Décision** :
  - `springdoc-openapi-starter-webmvc-ui` en version 3.1.x, la série qui suit Spring Boot 4.1 ;
  - le contrat est généré depuis les controllers et les DTO (`/v3/api-docs`), et Swagger UI est servi sur `/swagger-ui.html` ;
  - le test `OpenApiExportTest` réécrit `docs/openapi.json` à chaque `./mvnw verify`, trié par clés pour des diffs stables ;
  - chaque route documente ses codes de réponse avec `@Operation` et `@ApiResponse`.
- **Alternatives écartées** :
  - écrire `openapi.json` à la main (« design first ») : le contrat et le code divergent vite ;
  - le plugin Maven de springdoc : il démarre l'application avec une vraie base, alors que le test tourne sur H2.
- **Conséquences** :
  - toute PR qui change une route ou un DTO montre aussi le diff de `docs/openapi.json` (skill `maj-openapi`) ;
  - le schéma de sécurité `bearer` sera ajouté au contrat avec Spring Security et JWT ;
  - Swagger UI est accessible sans authentification tant que Spring Security n'est pas en place (données fictives uniquement).

## ADR-006 · Migrations générées depuis les entités avec Liquibase, appliquées par Flyway

- **Date** : 2026-12-20
- **Statut** : Proposée
- **Contexte** : le schéma évolue avec les entités JPA. Les migrations étaient écrites entièrement à la main ; leur génération doit être automatique. Flyway (édition gratuite) applique des scripts mais n'en génère pas.
- **Décision** :
  - `back/generer-migration.sh <description>` démarre une base PostgreSQL 17 jetable (Docker), y rejoue les migrations, puis `liquibase:diff` (profil Maven `generer-migration`, extension `liquibase-hibernate7`) compare les entités à cette base ;
  - le script écrit `V<n>__<description>.sql` en ne gardant que les ajouts (`CREATE ...`, `ALTER TABLE ... ADD ...`), à relire avant de commiter ;
  - Flyway et l'étape Jenkins restent inchangés (ADR-003) : Liquibase n'est utilisé ni à l'exécution ni par le pipeline.
- **Alternatives écartées** :
  - passer entièrement à Liquibase : migrations existantes, historique des bases, Jenkins et comptes à reprendre ;
  - `ddl-auto: update` : modifie la base sans script relu ni versionné ;
  - garder les suppressions et modifications proposées : les entités ne décrivent ni les longueurs ni les contraintes d'unicité, la génération proposerait de les retirer.
- **Conséquences** :
  - deux outils, chacun avec un seul rôle (générer, appliquer) ; Docker nécessaire sur le poste pour générer ;
  - suppressions, renommages, modifications de colonnes et données de référence restent écrits à la main ; un renommage de champ serait vu comme un ajout ;
  - Liquibase 5 est distribué sous licence FSL : usage comme outil de développement uniquement.

