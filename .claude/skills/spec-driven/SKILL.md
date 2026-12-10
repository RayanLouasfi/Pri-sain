---
name: spec-driven
description: Méthode de travail spec-driven pour PRI-SAIN V2. À utiliser avant toute implémentation d'une user story ou d'une fonctionnalité, pour lire la spec, lever les ambiguïtés et limiter le périmètre à ce qui est demandé.
---

# Travail spec-driven

1. **Lire la spec d'abord** : le contexte du projet (acteurs, cas d'utilisation, règles métier) et la user story visée. Ne rien coder avant.
2. **Lister les ambiguïtés** (règle floue, rôle non précisé, comportement limite) et les poser à l'utilisateur. Ne pas deviner : proposer une valeur par défaut et attendre la validation.
3. **Ne coder que ce qui est demandé.** Une idée de fonctionnalité en plus se propose, elle ne s'implémente pas.
4. **Vocabulaire métier** : nommer classes, variables et tests d'après le vocabulaire du domaine (voir le skill `regles-metier`).
5. **Périmètre** : chaque personne ne touche que sa partie. Rayan : accès et rôles, détenus/bracelets/dossier médical, simulateur et mocks, configuration des seuils, audit et statistiques. Ayman : détection des alertes par seuils, suivi temps réel, carte, prédiction de tendance, et le reste. Signaler tout besoin de modifier du code de l'autre.
6. **Terminer** : tests et lint verts, puis résumer ce qui est fait, ce qui ne l'est pas et ce qui reste à valider.