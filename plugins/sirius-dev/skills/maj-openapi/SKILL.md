---
name: maj-openapi
description: Régénère le contrat d'API docs/openapi.json de PRI-SAIN à partir du code. À utiliser après tout ajout, suppression ou modification d'un endpoint, d'un DTO ou d'un code de réponse.
---

# Mettre à jour le contrat OpenAPI

Le contrat est généré depuis les controllers et les DTO par springdoc, puis versionné dans `docs/openapi.json`. Le front s'appuie dessus pour typer `src/api/`.

1. **Documenter le code** : sur chaque route, les codes de réponse possibles (`@ApiResponse` : 200/201, 400, 401, 404, 409...) et les routes protégées par JWT (schéma `bearer`). Les DTO restent des `record` aux noms du lexique.
2. **Régénérer** : lancer `cd back && ./mvnw verify`. Le test d'export du contrat écrit `docs/openapi.json` à partir de `/v3/api-docs`.
3. **Relire le diff de `docs/openapi.json`** : seules les routes et schémas voulus ont changé. Un changement non prévu signale une erreur dans un controller ou un DTO.
4. **Front** : adapter les types de `front/src/api/` au nouveau contrat, puis `cd front && npm run lint && npm test`.
5. **Commiter** `docs/openapi.json` avec le code qui l'a fait changer, dans le même commit.
6. **Vérifier dans Swagger UI** (`/swagger-ui.html`, back lancé en local) : bouton **Authorize** avec un JWT, puis **Try it out** sur la route modifiée.

Si springdoc n'est pas encore installé (aucune dépendance `springdoc-openapi-starter-webmvc-ui` dans `back/pom.xml`, aucun test d'export), le mettre en place d'abord dans une story dédiée, avec un ADR.
