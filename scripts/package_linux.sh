#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
command -v jpackage >/dev/null || { echo 'jpackage from JDK 17+ is required' >&2; exit 1; }
bash "$ROOT/scripts/build_desktop.sh"
# Keep --input isolated from existing installers/archives to avoid accidental recursion.
mkdir -p "$ROOT/desktop/native-packages" "$ROOT/desktop/build/package-input"
rm -f "$ROOT/desktop/build/package-input"/*
cp "$ROOT/desktop/dist/ArcMathStudio-Desktop-v4.26.18.jar" "$ROOT/desktop/build/package-input/"
rm -rf "$ROOT/desktop/native-packages/ArcMathStudio"
jpackage --type app-image --name ArcMathStudio --app-version 4.26.18 \
  --input "$ROOT/desktop/build/package-input" --main-jar ArcMathStudio-Desktop-v4.26.18.jar \
  --main-class com.novacalc.desktop.SwingLauncher \
  --dest "$ROOT/desktop/native-packages"
"$ROOT/desktop/native-packages/ArcMathStudio/bin/ArcMathStudio" --self-test
if command -v xvfb-run >/dev/null && command -v timeout >/dev/null; then
    set +e
    timeout 5 xvfb-run -a "$ROOT/desktop/native-packages/ArcMathStudio/bin/ArcMathStudio" > "$ROOT/desktop/build/native-gui.log" 2>&1
    rc=$?
    set -e
    if [ "$rc" -ne 124 ] || [ -s "$ROOT/desktop/build/native-gui.log" ]; then
        echo "Native launcher GUI smoke test failed (exit $rc)" >&2
        cat "$ROOT/desktop/build/native-gui.log";exit 1
    fi
    echo 'PASS: Linux native executable launched and remained open'
fi

# A fully self-contained tarball is the distro-independent deliverable.
tar -C "$ROOT/desktop/native-packages" -cf - ArcMathStudio | xz -0 -T2 > "$ROOT/desktop/dist/ArcMathStudio_v4.26.18_Linux_Portable.tar.xz"
printf 'PORTABLE: %s\n' "$ROOT/desktop/dist/ArcMathStudio_v4.26.18_Linux_Portable.tar.xz"
# Optional rootless Debian package, built by a separate script to prevent recursion.
if [ "${PACKAGE_DEB:-0}" = 1 ]; then
    bash "$ROOT/scripts/package_linux_deb.sh"
fi
