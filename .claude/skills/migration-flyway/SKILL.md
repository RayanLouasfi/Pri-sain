---
name: migration-flyway
description: Gestion du schéma PostgreSQL de PRI-SAIN V2 uniquement via Flyway. À utiliser pour créer ou modifier une table, une colonne, une contrainte ou des données de référence.
---

# Schéma via Flyway uniquement

## Règles
- Le schéma ne se modifie que par des migrations dans `back/src/main/resources/db/migration/`.
- Nommage : `V<n>__<description_en_snake_case>.sql` (ex. `V1__creer_tables_detenu_bracelet.sql`). Numéros consécutifs ; coordonner avec Ayman pour éviter deux `V3`.
- **Ne jamais modifier une migration déjà commitée/appliquée** : en créer une nouvelle.
- JPA ne génère pas le schéma : `spring.jpa.hibernate.ddl-auto=validate` (ou `none`).
- PostgreSQL 17 : types adaptés (`uuid` ou `bigint` identity, `timestamptz`, `numeric` pour les mesures décimales).

## Contraintes d'intégrité à porter par le schéma
- `UNIQUE` sur `bracelet.numero_serie` et `detenu.numero_ecrou`.
- Association bracelet-détenu 1 pour 1 : `UNIQUE` sur la clé étrangère dans les deux sens.
- Seuils stockés en table (valeurs par défaut insérées par migration), jamais en dur dans le code.
- Journal d'audit : pas de `UPDATE`/`DELETE` applicatif ; envisager un trigger ou des droits qui l'interdisent.
- Clés étrangères et `NOT NULL` explicites ; index sur les colonnes de recherche (détenu, horodatage des mesures, état des alertes).

## Vérification
Démarrer l'application sur une base vide : toutes les migrations passent et la validation JPA réussit.
