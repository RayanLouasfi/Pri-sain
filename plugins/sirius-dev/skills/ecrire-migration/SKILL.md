---
name: ecrire-migration
description: Ajoute une migration Flyway versionnée au back de PRI-SAIN. À utiliser dès qu'on crée ou modifie une table, une colonne, une contrainte, un index ou des données de référence.
---

# Écrire une migration Flyway

Complète le skill `migration-flyway` (règles du schéma).

1. **Numéro** : lire le dernier fichier de `back/src/main/resources/db/migration/` et prendre le numéro suivant. Vérifier sur `main` et dans les branches ouvertes de l'autre membre qu'aucun `V<n>` identique n'est en cours.
2. **Générer d'abord** (ajout d'une table, d'une colonne ou d'une relation) : modifier l'entité JPA, démarrer Docker, puis `cd back && ./generer-migration.sh <description_en_snake_case>` (ADR-006). Le script écrit le fichier avec le bon numéro. Le relire : compléter les longueurs, `not null`, `unique` et index (déclarés dans l'entité ou ajoutés à la main), et vérifier qu'un champ renommé n'est pas devenu une nouvelle colonne vide. Pour une suppression, une modification ou des données de référence, écrire le fichier à la main (étapes suivantes).
3. **Fichier** : créer `V<n>__<description_en_snake_case>.sql` (deux tirets bas), par exemple `V2__creer_tables_etage_zone_cellule.sql`.
4. **SQL** : du DDL pour la structure (`create table`, `alter table`, contraintes `not null`, `unique`, clés étrangères, index), puis éventuellement des données de référence. PostgreSQL 17 : `bigint generated always as identity`, `timestamptz`, `numeric`.
5. **Jamais** modifier une migration déjà fusionnée : toute correction est une nouvelle migration.
6. **Entités JPA** : aligner les entités sur le nouveau schéma (`ddl-auto: validate` refuse tout écart).
7. **Tester** : `cd back && ./mvnw verify` (les migrations sont rejouées sur H2) ; sur la base Docker locale : `./mvnw spring-boot:run` démarre sans erreur.
8. **Déploiement** : rien à faire à la main. Sur `main` (staging) et sur un tag (production), Jenkins lance `./mvnw flyway:migrate` avec le compte `migration_user_<env>` avant de déployer le back, qui tourne avec `app_user_<env>` (voir ADR-003).
9. **ADR** si le choix est structurant (nouvelle table centrale, changement de type de clé, suppression de données) : skill `rediger-adr`.
