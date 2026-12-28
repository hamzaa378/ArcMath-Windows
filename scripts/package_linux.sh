#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo 'Invalid VERSION' >&2; exit 2; }
JDK_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}"
JPACKAGE="${JDK_BIN}jpackage"
command -v "$JPACKAGE" >/dev/null || { echo 'jpackage from a full JDK 17+ is required' >&2; exit 1; }
JAR="ArcMathStudio-Desktop-v$VERSION.jar"
if [[ "${SKIP_BUILD:-0}" != 1 ]]; then bash "$ROOT/scripts/build_desktop.sh"; fi
[[ -f "$ROOT/desktop/dist/$JAR" ]] || { echo "Build $JAR first." >&2;exit 2; }
ARCH="$(uname -m)"
case "$ARCH" in x86_64|aarch64) ;; *) echo "Unsupported Linux package architecture: $ARCH" >&2; exit 2;; esac
# Build only on the desired native ABI; a Linux JVM is never used in a Windows installer.
OUT="$ROOT/desktop/native-packages"
INPUT="$(mktemp -d "$ROOT/desktop/build/package-input.XXXXXX")"
trap 'rm -rf -- "$INPUT"' EXIT
mkdir -p "$OUT"
cp "$ROOT/desktop/dist/$JAR" "$INPUT/"
rm -rf -- "$OUT/ArcMathStudio"
runtime_args=()
if [[ -n "${RUNTIME_IMAGE:-}" ]]; then
    [[ -r "$RUNTIME_IMAGE/lib/libawt_xawt.so" && -r "$RUNTIME_IMAGE/lib/modules" ]] || { echo 'RUNTIME_IMAGE must be a complete Linux desktop Java runtime.' >&2; exit 2; }
    runtime_args+=(--runtime-image "$RUNTIME_IMAGE")
fi
"$JPACKAGE" "${runtime_args[@]}" --type app-image --name ArcMathStudio --app-version "$VERSION" \
  --input "$INPUT" --main-jar "$JAR" \
  --main-class com.novacalc.desktop.SwingLauncher --icon "$ROOT/desktop/src/main/resources/com/novacalc/desktop/arcmathstudio.png" \
  --dest "$OUT" --vendor "ArcMath Studio Project" --description "Scientific and business calculator"
IMAGE="$OUT/ArcMathStudio"
[[ -r "$IMAGE/lib/runtime/lib/libawt_xawt.so" ]] || { echo 'Bundled image lacks Linux desktop AWT. Use a complete desktop JDK/runtime image, or package_linux_system.sh.' >&2;exit 2; }
cp "$ROOT/desktop/installer/linux/"{install-user.sh,uninstall-user.sh,arcmathstudio.svg} "$IMAGE/"
cp "$ROOT/docs/THIRD_PARTY_RUNTIME_NOTICES.md" "$IMAGE/"
printf '%s\n' "$VERSION" > "$IMAGE/VERSION"
"$IMAGE/bin/ArcMathStudio" --self-test
# GUI launch is an explicit test, not proof from an inaccessible display.
if [[ "${SMOKE_GUI:-0}" = 1 ]]; then
    command -v xvfb-run >/dev/null && command -v timeout >/dev/null || { echo 'SMOKE_GUI=1 requires Xvfb and timeout' >&2;exit 2; }
    set +e
    timeout 8 xvfb-run -a "$IMAGE/bin/ArcMathStudio" > "$ROOT/desktop/build/native-gui.log" 2>&1
    rc=$?
    set -e
    if [[ "$rc" != 124 ]] || grep -Eqi 'Exception in thread|AWTError|Could not find or load main class' "$ROOT/desktop/build/native-gui.log"; then
        echo "Native launcher GUI smoke test failed (exit $rc)" >&2
        cat "$ROOT/desktop/build/native-gui.log";exit 1
    fi
    echo 'PASS: Linux native executable launched and remained open under Xvfb'
else
    echo 'GUI smoke not requested; self-test is verified, native GUI not asserted.'
fi
MIN_GLIBC="$(bash "$ROOT/scripts/linux_glibc_min.sh" "$IMAGE")"
printf 'Architecture: %s\nMinimum referenced GLIBC symbol version: %s\nBuild runtime: %s\n' "$ARCH" "$MIN_GLIBC" "$("$JPACKAGE" --version)" > "$IMAGE/BUILD_COMPATIBILITY.txt"
# The archive has its bundled runtime and an optional non-root app-menu installer.
ARCHIVE="$ROOT/desktop/dist/ArcMathStudio_v${VERSION}_Linux_${ARCH}_Portable.tar.xz"
tar -C "$OUT" -cf - ArcMathStudio | xz -0 -T2 > "$ARCHIVE"
printf 'PORTABLE: %s (GLIBC >= %s, native %s)\n' "$ARCHIVE" "$MIN_GLIBC" "$ARCH"
if [[ "${PACKAGE_DEB:-0}" = 1 ]]; then SKIP_IMAGE=1 bash "$ROOT/scripts/package_linux_deb.sh"; fi
