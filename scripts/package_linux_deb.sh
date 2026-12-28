#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
command -v dpkg-deb >/dev/null 2>&1 || { echo 'dpkg-deb required on a Debian-family build machine' >&2;exit 2; }
IMAGE="$ROOT/desktop/native-packages/ArcMathStudio"
ARCH="$(dpkg --print-architecture)"
case "$ARCH" in amd64|arm64) ;; *) echo "Unsupported Debian architecture: $ARCH" >&2;exit 2;; esac
if [[ "${SKIP_IMAGE:-0}" != 1 || ! -x "$IMAGE/bin/ArcMathStudio" || "$(cat "$IMAGE/VERSION" 2>/dev/null || true)" != "$VERSION" ]]; then
    PACKAGE_DEB=0 bash "$ROOT/scripts/package_linux.sh"
fi
GLIBC="$(bash "$ROOT/scripts/linux_glibc_min.sh" "$IMAGE")"
# Referenced symbols alone do not establish all runtime requirements.
# Keep a conservative vendor-runtime floor even when the binary imports
# older GLIBC symbols (e.g. the Temurin 17 x64 runtime).
GLIBC="$(printf '%s\n%s\n' "$GLIBC" 2.17 | sort -V | tail -n1)"
DIR="$(mktemp -d "$ROOT/desktop/build/deb-root.XXXXXX")"
EXTRACT="$(mktemp -d "$ROOT/desktop/build/deb-check.XXXXXX")"
trap 'rm -rf -- "$DIR" "$EXTRACT"' EXIT
mkdir -p "$DIR/DEBIAN" "$DIR/usr/lib/arcmathstudio" "$DIR/usr/bin" "$DIR/usr/share/applications" "$DIR/usr/share/icons/hicolor/scalable/apps"
cp -a "$IMAGE/." "$DIR/usr/lib/arcmathstudio/"
# User-local installers belong only to the portable archive, not the package.
rm -f "$DIR/usr/lib/arcmathstudio/install-user.sh" "$DIR/usr/lib/arcmathstudio/uninstall-user.sh"
ln -s ../lib/arcmathstudio/bin/ArcMathStudio "$DIR/usr/bin/arcmathstudio"
cp "$ROOT/desktop/installer/linux/arcmathstudio.svg" "$DIR/usr/share/icons/hicolor/scalable/apps/arcmathstudio.svg"
# Java desktop runtime dependencies, plus measured GLIBC lower bound.
cat > "$DIR/DEBIAN/control" <<CONTROL
Package: arcmathstudio
Version: $VERSION
Section: science
Priority: optional
Architecture: $ARCH
Maintainer: ArcMath Studio Project
Depends: libc6 (>= $GLIBC), libgcc-s1 | libgcc1, libstdc++6, zlib1g, libx11-6, libxext6, libxi6, libxtst6, libxrender1, libxrandr2, libfreetype6, libfontconfig1, libasound2t64 | libasound2, libgl1
Description: ArcMath Studio scientific desktop calculator
 A Java AST-based scientific and business calculator with four physical
 calculator profiles and ArcMath Advanced. Bundles a JVM.
CONTROL
cat > "$DIR/usr/share/applications/arcmathstudio.desktop" <<'DESKTOP'
[Desktop Entry]
Version=1.0
Type=Application
Name=ArcMath Studio
Comment=Scientific and business calculator
Exec=/usr/bin/arcmathstudio
Icon=arcmathstudio
Terminal=false
Categories=Utility;Calculator;
DESKTOP
if command -v desktop-file-validate >/dev/null; then desktop-file-validate "$DIR/usr/share/applications/arcmathstudio.desktop"; fi
chmod 755 "$DIR" "$DIR/DEBIAN"
chmod g-s "$DIR" "$DIR/DEBIAN"
chmod 644 "$DIR/DEBIAN/control" "$DIR/usr/share/applications/arcmathstudio.desktop" "$DIR/usr/share/icons/hicolor/scalable/apps/arcmathstudio.svg"
DEB="$ROOT/desktop/dist/arcmathstudio_${VERSION}_${ARCH}.deb"
dpkg-deb -Zgzip -z3 --root-owner-group --build "$DIR" "$DEB"
dpkg-deb --extract "$DEB" "$EXTRACT"
"$EXTRACT/usr/lib/arcmathstudio/bin/ArcMathStudio" --self-test
[[ "$(readlink "$EXTRACT/usr/bin/arcmathstudio")" = '../lib/arcmathstudio/bin/ArcMathStudio' ]]
dpkg-deb --info "$DEB"
printf 'PASS: Debian package extracted, native JVM launcher self-tested, desktop metadata verified. Installation on target distro remains unverified.\n'
