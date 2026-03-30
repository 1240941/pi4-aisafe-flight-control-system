#!/usr/bin/env bash
# VM / server deploy step: same automated checks as CI (verify) plus dependency copy.
# After success, start a console with run-backoffice.sh, run-user.sh, etc.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
exec ./smoke-unix.sh "$@"
