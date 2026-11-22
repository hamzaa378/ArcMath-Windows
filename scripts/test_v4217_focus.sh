#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# Previous version's complete focused suite is deliberately not silently skipped.
bash "$ROOT/scripts/test_v4216_focus.sh"
OUT="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/engine-tests/V4217AdvancedStudioUiTest.java"
java -cp "$OUT" V4217AdvancedStudioUiTest
printf '%s\n' 'PASS: v4.21.7 focused source regressions. Native APK and physical device checks are separate.'
