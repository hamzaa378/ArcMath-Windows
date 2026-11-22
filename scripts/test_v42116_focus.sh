#!/usr/bin/env bash
# Linux/macOS source-level Advanced-only regression gate; no Android SDK required.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
case "${1:-}" in
  --with-inherited) bash scripts/test_v42115_focus.sh --with-inherited ;;
  '') ;;
  *) echo 'Usage: bash scripts/test_v42116_focus.sh [--with-inherited]' >&2; exit 2 ;;
esac
OUT="$ROOT/engine-tests/out"
UI="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT"   "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java   "$ROOT/engine-tests/V42116AdvancedIntegrationTest.java"
java -cp "$OUT" V42116AdvancedIntegrationTest
bash scripts/check_android_sources_with_stubs.sh
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI"   "$ROOT/engine-tests/V42116SurfaceUiTest.java"
java -cp "$UI" V42116SurfaceUiTest
python3 scripts/check_v4219_physical_fidelity.py
python3 scripts/verify_v42116_manifest.py
printf 'PASS: v4.21.16 focused source, 3D project/probe, real roots, geometry constraints, synchronized graph/table and physical-mode preservation.\n'
printf 'NOT VERIFIED: native Gradle APK, device acceptance, full general-purpose CAS, full historical suite.\n'
