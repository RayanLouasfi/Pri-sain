# Infrastructure

## Vue d'ensemble

Deux environnements (staging et production) sur des VM vSphere, plus une VM Jenkins et une VM base de données.

```mermaid
flowchart LR
    GH[GitHub] -->|scruté toutes les heures| J[prisain-jenkins]
    J -->|jar + front, par SSH| SP & SB
    J -->|tag + validation| PP & PB
    subgraph Staging
        SP[proxy Nginx] -->|/api/| SB[back Spring Boot :8081]
    end
    subgraph Production
        PP[proxy Nginx] -->|/api/| PB[back Spring Boot :8082]
    end
    SB --> DB[(prisain-db<br>PostgreSQL 17)]
    PB --> DB
```

## Machines

Les VM sont reliées par le réseau virtuel vSphere du projet : vSwitch `V115`.

| VM | Rôle | Adresse |
|---|---|---|
| `prisain-jenkins` | Build, tests, déploiement | 10.0.0.0/24 (réseau CI/CD), http://172.31.253.106:8080 |
| `prisain-staging-proxy` | Nginx : front et proxy `/api/` | 10.0.0.1, http://172.31.253.100 |
| `prisain-staging-back` | Service `prisain-back-staging` | 10.0.0.2, port 8081 |
| `prisain-prod-proxy` | Nginx : front et proxy `/api/` | 10.0.0.11, http://172.31.249.36 |
| `prisain-prod-back` | Service `prisain-back-prod` | 10.0.0.12, port 8082 |
| `prisain-db` | PostgreSQL 17 | 10.0.3.3 (staging), 10.0.4.3 (production) |

Les adresses 172.31.x.x (réseau de l'école) sont attribuées par DHCP et peuvent changer.

## Base de données

- Une base et un utilisateur par environnement : `prisain_staging` et `prisain_prod`.
- Chaque base n'est accessible que depuis son back (pare-feu et `pg_hba.conf`).
- Le schéma est géré par Flyway, appliqué au démarrage du back.
- Les identifiants sont dans `/etc/prisain/<env>.env` sur chaque VM back (lisible par root seul), jamais dans le dépôt.

## Déploiement

Pipeline : [`Jenkinsfile`](../Jenkinsfile).

| Déclencheur | Ce que fait Jenkins |
|---|---|
| Branche | Build et tests du back et du front |
| `main` | Idem, puis déploiement en **staging** |
| Tag `v*`, build lancé à la main | Idem, puis **production** après validation manuelle |

Un déploiement copie le jar dans `/opt/prisain/<env>/`, redémarre le service, remplace le front dans
`/var/www/prisain-<env>/` et vérifie `GET /api/sante`.

Jenkins accède aux VM avec la clé SSH du credential `prisain-deploy`.

## Limites connues

- Pas encore d'authentification : données fictives uniquement.
- Accès en HTTP, sans TLS.
