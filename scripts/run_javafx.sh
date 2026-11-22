#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
bash "$ROOT/scripts/build_javafx.sh"
exec java --module-path "$JAVAFX_SDK_LIB" --add-modules javafx.controls \
 -cp "$ROOT/desktop/build/classes:$ROOT/desktop/build/javafx-classes" com.novacalc.desktop.fx.NovaCalcFx "$@"
