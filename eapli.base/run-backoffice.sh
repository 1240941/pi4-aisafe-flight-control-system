#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
VER=1.4.0-SNAPSHOT
MOD=exemplo.app.backoffice.console
JAR="$SCRIPT_DIR/$MOD/target/${MOD}-${VER}.jar"
MAIN=eapli.exemplo.app.backoffice.console.ExemploBackoffice

if [[ ! -f "$JAR" ]]; then
  echo "Missing $JAR — run ./build-all.sh from $(pwd) first." >&2
  exit 1
fi

exec java -cp "${JAR}:${SCRIPT_DIR}/${MOD}/target/dependency/*" "$MAIN" "$@"
