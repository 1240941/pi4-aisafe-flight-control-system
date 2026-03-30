#!/usr/bin/env bash
# Sanity-check a Unix-like host before build or deploy (JDK 21 + Maven on PATH).
set -euo pipefail

if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: java is not on PATH (install JDK 21, e.g. Temurin)." >&2
  exit 1
fi
if ! command -v mvn >/dev/null 2>&1; then
  echo "ERROR: mvn is not on PATH (install Apache Maven 3.9+)." >&2
  exit 1
fi

echo "java:"
java -version 2>&1 | head -n 1
echo "mvn:"
mvn -version 2>&1 | head -n 1
