#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${DATABASE_URL:-}" && "${DATABASE_URL}" != jdbc:* ]]; then
  # postgres://user:pass@host:port/db -> JDBC + discrete credentials
  proto_stripped="${DATABASE_URL#*://}"
  creds="${proto_stripped%%@*}"
  hostpart="${proto_stripped#*@}"
  export DB_USER="${creds%%:*}"
  export DB_PASSWORD="${creds#*:}"
  export DATABASE_URL="jdbc:postgresql://${hostpart}"
  export DB_DRIVER="org.postgresql.Driver"
  echo "[detailer] Rewrote DATABASE_URL for JDBC (${hostpart%%/*})"
fi

export PORT="${PORT:-8080}"
echo "[detailer] Starting on port ${PORT}"
exec java -jar /app/app.jar
