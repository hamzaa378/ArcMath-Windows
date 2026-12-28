#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
if [ ! -f "$ROOT/desktop/dist/ArcMathStudio-Desktop-v$VERSION.jar" ]; then bash "$ROOT/scripts/build_desktop.sh"; fi
exec java -jar "$ROOT/desktop/dist/ArcMathStudio-Desktop-v$VERSION.jar" "$@"
