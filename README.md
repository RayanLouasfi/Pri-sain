# PRI-SAIN V2

Application de surveillance de la santé des détenus (projet ING2 EPISEN).

## Périmètre du projet

Un bracelet connecté (simulé) envoie la fréquence cardiaque, la SpO2 et le mouvement d'un détenu.
Quand les valeurs sont anormales, une alerte est créée et le personnel la traite.

- Gestion des détenus et des bracelets
- Simulation des bracelets et enregistrement des mesures
- Détection des alertes selon des seuils configurables
- Carte en temps réel et traitement des alertes
- Dossier médical
- Comptes, rôles et journal d'audit

Utilisateurs : gardiens, médecins et administrateurs. L'application complète les rondes, elle ne les remplace pas.

## État actuel

Fonctionnalité disponible aujourd'hui : **gérer les détenus** (liste et ajout), du navigateur jusqu'à la base de données.

## Tester en ligne (réseau de l'école)

| Environnement | Adresse |
|---|---|
| Staging | http://172.31.253.100/ |
| Production | http://172.31.249.36/ |
| Jenkins | http://172.31.253.106:8080/job/pri-sain/ |

Les adresses des proxys sont attribuées par DHCP : elles peuvent changer.

Scénario de test :

1. Ouvrir l'accueil : il doit afficher que l'API est connectée, avec le nom de l'environnement.
2. Cliquer sur **Gérer les détenus**.
3. Ajouter un détenu **fictif** (nom, prénom, numéro d'écrou) : il apparaît dans la liste.
4. Recharger la page : il est toujours là.
5. Réutiliser le même numéro d'écrou (même en minuscules) : l'ajout est refusé avec un message.

L'application n'a pas encore d'authentification : ne saisir que des données fictives.

## Le chemin d'une donnée

```
Navigateur (React) --> Nginx (proxy, /api/) --> Spring Boot (back) --> PostgreSQL 17 (VM dédiée)
```

Dans le code, pour l'ajout d'un détenu :

| Couche | Fichier |
|---|---|
| Page | `front/src/pages/DetenusPage.tsx` |
| Appel HTTP | `front/src/hooks/useDetenus.ts` puis `front/src/api/detenus.ts` |
| Controller (DTO) | `back/src/main/java/fr/episen/prisain/detenu/controller/DetenuController.java` |
| Service | `back/src/main/java/fr/episen/prisain/detenu/service/DetenuService.java` |
| Règle métier (fonction pure) | `back/src/main/java/fr/episen/prisain/detenu/rules/DetenuRules.java` |
| Repository | `back/src/main/java/fr/episen/prisain/detenu/repository/DetenuRepository.java` |
| Schéma de la base | `back/src/main/resources/db/migration/V1__creer_table_detenu.sql` |

API : `GET /api/sante`, `GET /api/detenus`, `POST /api/detenus`.

## Lancer en local

Prérequis : JDK 25 ou plus, Node.js 22.22 ou plus, Docker (démarré). Les ports 5432, 8080 et 5173 doivent être libres.

1. Base de données (à la racine du projet) :

   ```bash
   docker compose up -d
   ```

2. Back (dans un premier terminal) :

   ```bash
   cd back
   ./mvnw spring-boot:run
   ```

3. Front (dans un second terminal) :

   ```bash
   cd front
   npm ci
   npm run dev
   ```

4. Ouvrir http://localhost:5173/

Si le port 8080 est déjà pris, lancer le back avec `SERVER_PORT=8090 ./mvnw spring-boot:run` et le front avec `PRISAIN_API=http://localhost:8090 npm run dev`.

Voir les données dans la base :

```bash
docker compose exec db psql -U prisain -d prisain -c "select * from detenu"
```

## Tests

Les tests n'ont besoin ni de Docker ni de PostgreSQL (base H2 en mémoire).

```bash
cd back && ./mvnw verify
```

```bash
cd front && npm ci && npm run lint && npm test && npm run build
```

## Intégration et livraison

1. Une branche par user story, puis une pull request vers `main`.
2. Jenkins construit et teste la branche, sans rien déployer.
3. La fusion dans `main` déploie automatiquement le **staging**.
4. Un tag (`v1.2.0` par exemple) permet de livrer en **production** : le build du tag est lancé à la main dans Jenkins, puis validé avec **Déployer**.

Aucun mot de passe des VM n'est dans le dépôt : l'accès à la base est défini par les variables d'environnement `PRISAIN_DB_URL`, `PRISAIN_DB_USER` et `PRISAIN_DB_PASSWORD`.

## Organisation

```
back/             API Java 25, Spring Boot 4 (controller, service, rules, repository)
front/            React 19, TypeScript, Vite (pages, components, hooks, api, rules)
compose.yaml      PostgreSQL 17 pour le développement local
Jenkinsfile       Pipeline de build, tests, migrations et déploiement
docs/             Lexique, ADR, infrastructure, diagrammes Mermaid
AGENTS.md         Consignes des agents de code (plus back/AGENTS.md et front/AGENTS.md)
.claude/skills/   Règles de travail du projet
plugins/          Marketplace interne : plugin sirius-dev (agents et skills)
```

Le plugin `sirius-dev` est déclaré dans `.claude/settings.json` : Claude Code le propose à l'ouverture du projet (après avoir fait confiance au dossier). S'il n'apparaît pas dans `/plugin`, lancer à la racine `claude plugin marketplace add ./plugins --scope project` puis `claude plugin install sirius-dev@sirius`.
