#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
if [ ! -f "$ROOT/desktop/dist/ArcMathStudio-Desktop-v4.26.18.jar" ]; then bash "$ROOT/scripts/build_desktop.sh"; fi
exec java -jar "$ROOT/desktop/dist/ArcMathStudio-Desktop-v4.26.18.jar" "$@"
