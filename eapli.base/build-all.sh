#!/usr/bin/env bash
# Package all modules and copy runtime dependencies (required by run-*.sh).
# Usage: ./build-all.sh           — incremental build
#        ./build-all.sh clean     — clean, then package + copy-dependencies
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

MVN_ARGS=()
if [[ "${1:-}" == "clean" ]]; then
  MVN_ARGS+=(clean)
  shift
fi

mvn -B "${MVN_ARGS[@]}" package dependency:copy-dependencies \
  "-Dmaven.javadoc.skip=true" \
  "$@"
