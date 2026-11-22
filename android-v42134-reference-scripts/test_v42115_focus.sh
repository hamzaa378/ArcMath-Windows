#!/usr/bin/env bash
# v4.21.15 bounded CAS, dependent geometry, discontinuity-aware 3D,
# linked 3D section and physical calculator isolation checks.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
case "${1:-}" in
  --with-inherited) bash scripts/test_v42114_focus.sh --with-inherited ;;
  '') ;;
  *) echo 'Usage: bash scripts/test_v42115_focus.sh [--with-inherited]' >&2; exit 2 ;;
esac
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
  "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT/engine-tests/V42115ExactCasGeometryTest.java"
java -cp "$OUT" V42115ExactCasGeometryTest
bash scripts/check_android_sources_with_stubs.sh
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
  "$ROOT/engine-tests/V42115SurfaceIntegrityTest.java" \
  "$ROOT/engine-tests/V42115AdvancedUiIsolationTest.java"
java -cp "$UI" V42115SurfaceIntegrityTest
java -cp "$UI" V42115AdvancedUiIsolationTest
python3 scripts/check_v4219_physical_fidelity.py
printf 'PASS: v4.21.15 CAS, geometry, 3D surface and Advanced notebook source gates.\n'
printf 'NOT VERIFIED: Native Android Gradle APK, physical device, general-purpose CAS, full historical suites.\n'
