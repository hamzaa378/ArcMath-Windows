#!/usr/bin/env bash
# v4.21.17 Advanced-only five-lab source gate. This is not an APK/device gate.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ "${1:-}" == '--with-inherited' ]]; then
  bash scripts/test_v42115_focus.sh
elif [[ "${1:-}" != '' ]]; then
  echo 'Usage: bash scripts/test_v42117_focus.sh [--with-inherited]' >&2; exit 2
fi
OUT="$ROOT/engine-tests/out"
UI="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" \
  "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT/engine-tests/V42117FiveLabsTest.java" \
  "$ROOT/engine-tests/V42116AdvancedIntegrationTest.java"
java -cp "$OUT" V42117FiveLabsTest
java -cp "$OUT" V42116AdvancedIntegrationTest
bash scripts/check_android_sources_with_stubs.sh
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
  "$ROOT/engine-tests/V42117FiveLabsUiTest.java" \
  "$ROOT/engine-tests/V42116SurfaceUiTest.java"
java -cp "$UI" V42117FiveLabsUiTest
java -cp "$UI" V42116SurfaceUiTest
python3 scripts/check_v4219_physical_fidelity.py
python3 scripts/verify_v42117_manifest.py
printf 'PASS: v4.21.17 math, UI, 3D shading/implicit, geometry, CAS, inference, regression and protected hardware-mode source gates.\n'
printf 'NOT VERIFIED: native Gradle build, real phone, full historical suite, complete general CAS/geometry/statistical environment.\n'
