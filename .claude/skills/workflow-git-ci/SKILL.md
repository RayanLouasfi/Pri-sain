---
name: workflow-git-ci
description: Workflow Git et CI/CD de PRI-SAIN V2 (monorepo front/ et back/, une branche par user story, Jenkinsfile). À utiliser pour créer une branche, commiter, ouvrir une PR ou modifier le pipeline.
---

# Git et CI/CD

## Monorepo
`front/` (React) et `back/` (Spring Boot) à la racine, plus le `Jenkinsfile`. Chaque dossier garde ses propres outils (Maven / npm).

## Branches et commits
- **Une branche par user story**, ex. `us/gerer-detenus`, `us/traiter-alerte`. Jamais de commit direct sur `main`.
- **Lint et tests au vert avant chaque commit** :
  - back : `./mvnw verify` (tests JUnit)
  - front : `npm run lint && npm test` (Vitest)
- Commits **petits et clairs**, un sujet par commit, message à l'impératif en français (ex. `Ajouter la règle de bracelet disponible`).
- Ne pas commiter de secrets (mots de passe, clés) ni de fichiers générés (`target/`, `node_modules/`).
- Ne pas modifier les fichiers de l'autre membre du groupe sans l'en informer.

## Pull request
Une PR par user story, avec : objectif, ce qui est testé, points à valider.

## Jenkinsfile (racine)
- Étapes : build et tests back, lint/tests/build front.
- **Staging : déploiement automatique** après succès sur la branche principale.
- **Production : manuelle, déclenchée sur un tag** (étape `input` de validation).
- Les identifiants passent par les credentials Jenkins, jamais en clair dans le fichier.
