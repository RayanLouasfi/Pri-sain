# Infrastructure

## Diagramme réseau

![Diagramme réseau](diagrams/reseau.svg)

## Ce qui a été mis en place dans l'hyperviseur (vSphere, hôte `esx3`)

- Un switch virtuel standard, `vSwitch115`, sans carte physique : les réseaux privés du projet restent isolés.
- Des réseaux (groupes de ports) séparés : CI/CD, STAGING, PROD, et un réseau base de données par environnement.
- Six VM sous Ubuntu, avec des adresses fixes sur les réseaux privés (netplan).
- Seuls les proxys et Jenkins ont une carte sur le réseau de l'école ; les back et la base n'y sont pas exposés.
- Pour installer PostgreSQL, `prisain-db` a reçu une carte réseau temporaire avec accès internet.

## Machines

| VM | Rôle | Réseaux |
|---|---|---|
| `prisain-jenkins` | Build, tests, déploiement ([Jenkins](http://172.31.253.106:8080)) | CI/CD, école |
| `prisain-staging-proxy` | Nginx : front et proxy `/api/` ([staging](http://172.31.253.100)) | CI/CD, STAGING, école |
| `prisain-staging-back` | Service `prisain-back-staging`, port 8081 | CI/CD, STAGING, base staging |
| `prisain-prod-proxy` | Nginx : front et proxy `/api/` ([production](http://172.31.249.36)) | CI/CD, PROD, école |
| `prisain-prod-back` | Service `prisain-back-prod`, port 8082 | CI/CD, PROD, base prod |
| `prisain-db` | PostgreSQL 17 | CI/CD, base staging, base prod |

Les adresses 172.31.x.x sont attribuées par DHCP et peuvent changer.

## Base de données

- Une base et un utilisateur par environnement : `prisain_staging` et `prisain_prod`.
- Chaque base n'est accessible que depuis son back (pare-feu et `pg_hba.conf`).
- Le schéma est géré par Flyway. Les migrations sont appliquées **par Jenkins**, avant chaque déploiement, avec le compte `migration_user_<env>` (ADR-003).
- Deux comptes par environnement, selon le moindre privilège. Les comptes PostgreSQL sont communs à tout le serveur, d'où le suffixe `<env>` (`staging` ou `prod`) :

  | Compte | Droits | Utilisé par |
  |---|---|---|
  | `migration_user_<env>` | DDL (création et modification du schéma) | Jenkins, étape « Migrations » |
  | `app_user_<env>` | DQL et DML (lecture et écriture des données) | Le back, en fonctionnement |

- Sur chaque VM back, `/etc/prisain/<env>.env` contient les identifiants de `app_user_<env>` et `PRISAIN_FLYWAY_AU_DEMARRAGE=false` (lisible par root seul), jamais dans le dépôt.
- Jenkins lit l'URL de la base et les identifiants de `migration_user_<env>` dans ses credentials `prisain-db-url-<env>` et `prisain-db-migration-<env>`. Le pare-feu et `pg_hba.conf` de `prisain-db` autorisent `migration_user_<env>` depuis la VM Jenkins.

## Déploiement

Pipeline : [`Jenkinsfile`](../Jenkinsfile).

| Déclencheur | Ce que fait Jenkins |
|---|---|
| Branche | Build et tests du back et du front |
| `main` | Idem, puis migrations Flyway et déploiement en **staging** |
| Tag `v*`, build lancé à la main | Idem, puis, après validation manuelle, migrations Flyway et déploiement en **production** |

Un déploiement copie le jar dans `/opt/prisain/<env>/`, redémarre le service, remplace le front dans
`/var/www/prisain-<env>/` et vérifie `GET /api/sante`.

Jenkins accède aux VM avec la clé SSH du credential `prisain-deploy`.

## Limites connues

- Pas encore d'authentification : données fictives uniquement.
- Accès en HTTP, sans TLS.
