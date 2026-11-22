#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
if [ -z "${JAVAFX_SDK_LIB:-}" ] || [ ! -f "$JAVAFX_SDK_LIB/javafx.controls.jar" ]; then
  echo 'Set JAVAFX_SDK_LIB to the lib/ directory of an installed JavaFX SDK (17+).' >&2; exit 2
fi
bash "$ROOT/scripts/build_desktop.sh"
FXOUT="$ROOT/desktop/build/javafx-classes";mkdir -p "$FXOUT"
javac --release 17 -encoding UTF-8 --module-path "$JAVAFX_SDK_LIB" --add-modules javafx.controls,javafx.swing \
  -cp "$ROOT/desktop/build/classes" -d "$FXOUT" \
  "$ROOT/desktop/javafx/src/main/java/com/novacalc/desktop/fx/NovaCalcFx.java"
echo 'JavaFX adapter compiled. To launch:'
echo "java --module-path \"$JAVAFX_SDK_LIB\" --add-modules javafx.controls,javafx.swing -cp \"$ROOT/desktop/build/classes:$FXOUT\" com.novacalc.desktop.fx.NovaCalcFx"
