#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
VERSION=8.11.1
DIST_DIR="${HOME}/.cache/novacalc-gradle"
EXEC="$DIST_DIR/gradle-$VERSION/bin/gradle"
if [[ ! -x "$EXEC" ]]; then
    if command -v gradle >/dev/null 2>&1; then
        exec gradle -p "$ROOT" "$@"
    fi
    if ! command -v curl >/dev/null || ! command -v unzip >/dev/null; then
        echo 'Install Gradle 8.11.1 or install curl and unzip.' >&2
        exit 1
    fi
    mkdir -p "$DIST_DIR"
    ZIP="$DIST_DIR/gradle-$VERSION-bin.zip"
    [[ -f "$ZIP" ]] || curl -fL --retry 2 "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
    unzip -q -o "$ZIP" -d "$DIST_DIR"
fi
exec "$EXEC" -p "$ROOT" "$@"
