#!/usr/bin/env bash
# ArcMath Studio v4.21.18 source gate. This does not build or install an Android APK.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
OUT="$ROOT/engine-tests/out"
UI="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT/engine-tests/V42118AdvancedDiagnosticsTest.java"
java -cp "$OUT" V42118AdvancedDiagnosticsTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/V42118AdvancedUiTest.java"
java -cp "$UI" V42118AdvancedUiTest
if [[ "${1:-}" == '--with-inherited' ]]; then
  javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" \
    "$ROOT/engine-tests/V42117FiveLabsTest.java" "$ROOT/engine-tests/V42116AdvancedIntegrationTest.java"
  java -cp "$OUT" V42117FiveLabsTest
  java -cp "$OUT" V42116AdvancedIntegrationTest
  javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V42117FiveLabsUiTest.java" "$ROOT/engine-tests/V42116SurfaceUiTest.java"
  java -cp "$UI" V42117FiveLabsUiTest
  java -cp "$UI" V42116SurfaceUiTest
elif [[ "${1:-}" != '' ]]; then echo 'Usage: bash scripts/test_v42118_focus.sh [--with-inherited]' >&2; exit 2
fi
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
python3 "$ROOT/scripts/verify_v42118_manifest.py"
echo 'PASS: v4.21.18 Advanced diagnostics/3D/statistical tests, source integrity and hardware-mode protection'
echo 'NOT VERIFIED: native APK build, real-phone acceptance and full historical regression suite'
