#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
command -v dpkg-deb >/dev/null 2>&1 || { echo 'dpkg-deb required on a Debian-family build machine' >&2; exit 2; }
if [ ! -x "$ROOT/desktop/native-packages/ArcMathStudio/bin/ArcMathStudio" ]; then
    bash "$ROOT/scripts/package_linux.sh"
fi
DIR="$ROOT/desktop/build/deb-root"
rm -rf "$DIR"
mkdir -p "$DIR/DEBIAN" "$DIR/usr/lib/arcmathstudio" "$DIR/usr/bin" "$DIR/usr/share/applications"
cp -a "$ROOT/desktop/native-packages/ArcMathStudio/." "$DIR/usr/lib/arcmathstudio/"
ln -s ../lib/arcmathstudio/bin/ArcMathStudio "$DIR/usr/bin/arcmathstudio"
cat > "$DIR/DEBIAN/control" <<'CONTROL'
Package: arcmathstudio
Version: 4.26.18
Section: science
Priority: optional
Architecture: amd64
Maintainer: ArcMath Studio Project
Depends: libc6 (>= 2.34), libx11-6, libxext6, libxi6, libxtst6, libfreetype6
Description: ArcMath Studio scientific desktop calculator
 A Java AST-based scientific calculator with fx-991ES and fx-991CW style
 interfaces, plus optional ArcMath Advanced features. Bundles a JVM.
CONTROL
cat > "$DIR/usr/share/applications/arcmathstudio.desktop" <<'DESKTOP'
[Desktop Entry]
Version=1.0
Type=Application
Name=ArcMath Studio
Comment=Scientific calculator, ES/CW style
Exec=/usr/bin/arcmathstudio
Icon=accessories-calculator
Terminal=false
Categories=Education;Science;Calculator;
DESKTOP
chmod g-s "$DIR/DEBIAN"
chmod 755 "$DIR/DEBIAN"
chmod 644 "$DIR/DEBIAN/control" "$DIR/usr/share/applications/arcmathstudio.desktop"
dpkg-deb -Zgzip -z1 --root-owner-group --build "$DIR" "$ROOT/desktop/dist/arcmathstudio_4.26.18_amd64.deb"
# Verify contents and launch an extracted copy without installing system-wide.
EXTRACT="$ROOT/desktop/build/deb-check"
rm -rf "$EXTRACT";mkdir -p "$EXTRACT"
dpkg-deb --extract "$ROOT/desktop/dist/arcmathstudio_4.26.18_amd64.deb" "$EXTRACT"
"$EXTRACT/usr/lib/arcmathstudio/bin/ArcMathStudio" --self-test
printf 'PASS: Debian package extracted, JVM launcher self-tested. Installation on target distro remains unverified.\n'
