# AGENTS.md · PRI-SAIN V2 (règles communes)

Consignes pour tout agent de code (et tout humain) qui travaille dans ce dépôt. Les consignes propres au back et au front sont dans `back/AGENTS.md` et `front/AGENTS.md`.

## Contexte
- Supervision de la santé des détenus : un bracelet simulé remonte fréquence cardiaque, SpO2 et mouvement ; au-delà d'un seuil, une alerte est créée et traitée par le personnel. Les détenus sont visibles sur une carte du bâtiment.
- Acteurs : Gardien, Médecin, Administrateur ; le Bracelet (simulateur) est un acteur système.
- Équipe : Rayan Louasfi et Ayman Bara. Le périmètre de chacun est dans le skill `spec-driven`.
- Monorepo : `back/` (Java 25, Spring Boot 4, JPA, Flyway, PostgreSQL 17), `front/` (React 19, TypeScript, Vite, TanStack Query, Tailwind), `Jenkinsfile` à la racine.

## Documentation à lire avant de coder
| Fichier | Contenu |
|---|---|
| `docs/lexique.md` | Vocabulaire métier et règles par entité : les noms du code en viennent |
| `docs/adr.md` | Décisions d'architecture (jamais effacées) |
| `docs/infrastructure.md` | VM, réseaux, déploiement |
| `docs/diagrams/` | Diagrammes d'analyse et de conception en Mermaid |

## Commandes
| Action | Commande |
|---|---|
| Base locale | `docker compose up -d` |
| Tests back | `cd back && ./mvnw verify` |
| Lancer le back | `cd back && ./mvnw spring-boot:run` |
| Lint, tests et build front | `cd front && npm ci && npm run lint && npm test && npm run build` |
| Lancer le front | `cd front && npm run dev` |

## Conventions
- **Spec-driven** : lire la user story, le lexique et les diagrammes avant de coder ; poser les ambiguïtés au lieu de deviner (skill `spec-driven`).
- **Une branche par user story** (`us/<nom>`), jamais de commit direct sur `main`. Fusion par pull request **approuvée par l'autre membre**.
- Commits petits, un sujet par commit, message à l'impératif en français.
- Lint et tests au vert avant chaque commit.
- Nommage fidèle au lexique (`Detenu`, `Bracelet`, `Mesure`, `Alerte`, `Seuil`...). Statuts et niveaux en MAJUSCULES.
- Toute décision d'architecture s'ajoute dans `docs/adr.md` (skill `rediger-adr`).

## Outillage IA
- Skills du projet : `.claude/skills/` (architecture, règles métier, Flyway, fonctions pures, audit, Git et CI, spec-driven).
- Plugin `plugins/sirius-dev` : agents `planificateur` → `developpeur` ⇄ `relecteur`, et skills `nouvelle-fonctionnalite`, `ecrire-migration`, `rediger-adr`, `maj-openapi`. Il est déclaré dans `.claude/settings.json`.

## Limites
- **Aucun secret dans le dépôt** : mots de passe, clés RSA, identifiants de base viennent de variables d'environnement ou des credentials Jenkins.
- Ne jamais coller de secret ni de donnée personnelle réelle dans un prompt. Données fictives uniquement.
- Ne pas modifier le code de l'autre membre sans le prévenir dans la PR.
- Ne jamais modifier une migration Flyway déjà fusionnée : en créer une nouvelle.
- Ne pas toucher au `Jenkinsfile` ni à l'infrastructure sans ADR.
- Ce que l'agent écrit, l'humain le relit ligne à ligne et le signe.
