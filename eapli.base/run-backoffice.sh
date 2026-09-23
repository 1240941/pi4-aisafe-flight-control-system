#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

VER=1.4.0-SNAPSHOT
MOD=aicontrol.app.backoffice.console
JAR="$SCRIPT_DIR/$MOD/target/${MOD}-${VER}.jar"
MAIN=eapli.aicontrol.app.backoffice.console.AiControlBackoffice

if [[ ! -f "$JAR" ]]; then
  echo "Missing $JAR" >&2
  echo "Build first:" >&2
  echo "  mvn -B -pl aicontrol.app.backoffice.console -am package dependency:copy-dependencies -DskipTests" >&2
  exit 1
fi

exec java -cp "${JAR}:${SCRIPT_DIR}/${MOD}/target/dependency/*" "$MAIN" "$@"
