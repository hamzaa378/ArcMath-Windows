#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT"
find "$ROOT/engine-tests/android-stubs" -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d "$OUT"
find "$ROOT/app/src/main/java" -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT"
echo 'PASS: Java UI sources compile against minimal Android API signature stubs.'
echo 'NOTE: This is NOT an Android SDK/Gradle build or emulator test.'
