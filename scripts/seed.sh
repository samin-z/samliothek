#!/usr/bin/env bash
# Load local demo books, copies, members, and loans into the Compose Postgres.
# Requires: docker compose up -d, and the app started once so Flyway has created tables.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if ! docker compose exec -T postgres pg_isready -U samliothek -d samliothek >/dev/null 2>&1; then
  echo "Postgres is not ready. Run: docker compose up -d" >&2
  exit 1
fi

docker compose exec -T postgres \
  psql -U samliothek -d samliothek -v ON_ERROR_STOP=1 \
  < "$ROOT/scripts/seed.sql"

echo "Seed applied. Try GET /api/books or GET /api/members?page=1"
echo "Sam's history: GET /api/members/<sam id>/history  (id from GET /api/members)"
