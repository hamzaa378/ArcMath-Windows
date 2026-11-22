#!/usr/bin/env bash
# Advanced graphing-calculator acceptance gate. Device APK is a separate step.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ "${1:-}" == '--with-inherited' ]]; then
  bash scripts/test_v42113_focus.sh --with-inherited
elif [[ $# -ne 0 ]]; then
  echo 'Usage: bash scripts/test_v42114_focus.sh [--with-inherited]' >&2; exit 2
fi
OUT="$ROOT/engine-tests/out"; mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
  "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT"/engine-tests/V42114GraphingExplorerTest.java \
  "$ROOT"/engine-tests/V42114NumericalSolverTest.java \
  "$ROOT"/engine-tests/V42114LinkedCalculusTest.java \
  "$ROOT"/engine-tests/V42114MultivariateScriptTest.java
for test in V42114GraphingExplorerTest V42114NumericalSolverTest V42114LinkedCalculusTest V42114MultivariateScriptTest; do
  java -cp "$OUT" "$test"
done
bash scripts/check_android_sources_with_stubs.sh
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
  "$ROOT"/engine-tests/V42114GraphingUiTest.java \
  "$ROOT"/engine-tests/V42114Surface3DTest.java
java -cp "$UI" V42114GraphingUiTest
java -cp "$UI" V42114Surface3DTest
python3 scripts/check_v4219_physical_fidelity.py
printf 'PASS: v4.21.14 graph explorer, live calculus, ODE, scripts, 3D and physical-mode fidelity source gates.\n'
printf 'NOT VERIFIED: Native Gradle APK and actual Android device acceptance.\n'
