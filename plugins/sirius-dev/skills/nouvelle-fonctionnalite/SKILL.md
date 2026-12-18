---
name: nouvelle-fonctionnalite
description: Mène une user story de PRI-SAIN de la spec au code testé et à la pull request, en enchaînant planificateur, développeur et relecteur. À utiliser dès qu'on démarre une user story ou une nouvelle fonctionnalité.
---

# Nouvelle fonctionnalité : de la story au code testé

1. **Branche** : partir d'un `main` à jour et créer `us/<nom-de-la-story>` (`git switch main && git pull && git switch -c us/<nom>`). Jamais de travail sur `main`.
2. **Spec** : rassembler la user story, ses critères d'acceptance et ses règles. S'il en manque, les demander avant d'aller plus loin.
3. **Planifier** : déléguer au sous-agent `planificateur`. Faire valider par l'humain son périmètre et ses ambiguïtés avant de coder.
4. **Développer** : déléguer au sous-agent `developpeur` avec le plan validé.
5. **Relire** : déléguer au sous-agent `relecteur` avec le diff (`git diff main...HEAD`).
6. **Boucler** : tant que le relecteur rend une remarque bloquante ou à corriger, renvoyer ses remarques au `developpeur`, puis relire à nouveau.
7. **Vérifier une dernière fois** : `cd back && ./mvnw verify` et `cd front && npm run lint && npm test && npm run build`, tous au vert.
8. **Documenter** : `docs/openapi.json` à jour (skill `maj-openapi`), ADR si une décision structurante a été prise (skill `rediger-adr`), diagrammes de la story dans `docs/diagrams/` si besoin.
9. **Pull request** vers `main`, avec :
   - **Objectif** : la story en une phrase ;
   - **Ce qui est testé** : les tests ajoutés, critère par critère ;
   - **À valider** : les ambiguïtés restantes et le code de l'autre membre touché.
   Ajouter l'autre membre comme reviewer. Il approuve avant toute fusion.
