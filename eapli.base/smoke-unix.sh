#!/usr/bin/env bash
# Smoke test for Linux/macOS/WSL: prerequisites + full Maven verify (matches CI intent).
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "== Preflight =="
./preflight.sh
echo ""
echo "== Maven verify + copy-dependencies =="
./quickbuild.sh "$@"
echo ""
echo "OK: smoke-unix.sh finished successfully."
