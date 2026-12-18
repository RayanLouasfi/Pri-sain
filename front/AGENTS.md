# AGENTS.md · front/ (application React)

Complète le `AGENTS.md` de la racine.

## Contexte
Application React 19 + TypeScript (Vite), données avec TanStack Query, routes avec React Router, style avec Tailwind. Elle appelle uniquement l'API `/api` du back (relayée par Vite en local, par Nginx sur les VM).

## Commandes
| Action | Commande |
|---|---|
| Installer | `npm ci` |
| Lancer en local | `npm run dev` puis http://localhost:5173 |
| Viser un back sur un autre port | `PRISAIN_API=http://localhost:8090 npm run dev` |
| Lint | `npm run lint` |
| Tests (Vitest) | `npm test` |
| Build | `npm run build` |

## Conventions
- `src/pages/` : écrans, assemblent hooks et composants.
- `src/components/` : présentation, réutilisables, **aucun appel API**.
- `src/hooks/` : `useQuery` / `useMutation` de TanStack Query, construits sur `api/`.
- `src/api/` : **seuls** appels HTTP, typés d'après le contrat `docs/openapi.json`. Aucun `fetch` ailleurs.
- `src/rules/` : fonctions pures (validation, libellés, règles d'affichage) avec leurs tests `*.test.ts` à côté.
- Pas de logique métier dans les composants ; noms issus du lexique (`docs/lexique.md`).

## Limites
- Aucune clé d'API ni secret dans le front : tout ce qui est dans le navigateur est public. Les API externes passent par le back.
- Le JWT est envoyé dans l'en-tête `Authorization: Bearer` par `api/`, jamais stocké dans le code.
- Les droits par rôle sont vérifiés par le back ; le front ne fait que masquer.
