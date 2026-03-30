#!/usr/bin/env bash
# Same checks as CI (verify) plus dependency copy for console launch scripts.
# Usage: ./quickbuild.sh
#        ./quickbuild.sh clean
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

MVN_ARGS=()
if [[ "${1:-}" == "clean" ]]; then
  MVN_ARGS+=(clean)
  shift
fi

mvn -B "${MVN_ARGS[@]}" verify dependency:copy-dependencies \
  "-Dmaven.javadoc.skip=true" \
  "$@"
