#!/usr/bin/env bash
# Génère la prochaine migration Flyway à partir des entités JPA (ADR-006).
# Usage : ./generer-migration.sh ajouter_telephone_detenu      (Docker doit être démarré)
set -euo pipefail
cd "$(dirname "$0")"

nom="${1:-}"
[[ "$nom" =~ ^[a-z0-9_]+$ ]] || { echo "Usage : $0 <description_en_snake_case>" >&2; exit 1; }

dossier=src/main/resources/db/migration
sortie=target/migration.postgresql.sql
# Base PostgreSQL jetable, sur un port libre, détruite à la fin : aucune base du projet n'est touchée.
mdp="$(openssl rand -hex 16)"
conteneur="$(docker run -d --rm -e POSTGRES_DB=prisain -e POSTGRES_PASSWORD="$mdp" -p 127.0.0.1::5432 postgres:17)"
trap 'docker rm -f "$conteneur" >/dev/null' EXIT
port="$(docker port "$conteneur" 5432/tcp | head -1 | sed 's/.*://')"
for _ in $(seq 1 60); do
  docker exec "$conteneur" pg_isready -h 127.0.0.1 -U postgres -d prisain >/dev/null 2>&1 && break
  sleep 1
done
url="jdbc:postgresql://127.0.0.1:$port/prisain"

rm -f "$sortie"
# 1. La base jetable reçoit toutes les migrations existantes.
FLYWAY_URL="$url" FLYWAY_USER=postgres FLYWAY_PASSWORD="$mdp" ./mvnw -B -q compile flyway:migrate
# 2. Liquibase écrit ce que les entités demandent en plus.
./mvnw -B -q -Pgenerer-migration compile liquibase:diff \
  -Dliquibase.url="$url" -Dliquibase.username=postgres -Dliquibase.password="$mdp"

# On ne garde que les ajouts (CREATE ..., ALTER TABLE ... ADD ...). Liquibase propose aussi de supprimer
# des contraintes ou de modifier des colonnes que les entités ne décrivent pas (longueurs, unicité) :
# ces changements-là restent écrits à la main.
ajouts="$(grep -E '^(CREATE |ALTER TABLE [^ ]+ ADD )' "$sortie" 2>/dev/null || true)"
ignores="$(grep -v -e '^--' -e '^[[:space:]]*$' "$sortie" 2>/dev/null | grep -c -v -E '^(CREATE |ALTER TABLE [^ ]+ ADD )' || true)"

if [[ -z "$ajouts" ]]; then
  echo "Aucun ajout à écrire : la base contient tout ce que les entités demandent."
  echo "($ignores différence(s) sans ajout ignorée(s), détail dans back/$sortie)"
  exit 0
fi

dernier="$(ls "$dossier" | sed -n 's/^V\([0-9][0-9]*\)__.*\.sql$/\1/p' | sort -n | tail -1)"
fichier="$dossier/V$((dernier + 1))__$nom.sql"
{
  echo "-- Générée par ./generer-migration.sh à partir des entités JPA. À relire avant de commiter."
  echo "$ajouts"
} > "$fichier"
echo "Migration écrite : back/$fichier ($ignores différence(s) non ajoutée(s), voir back/$sortie)"
cat "$fichier"
