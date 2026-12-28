#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
JAR="ArcMathStudio-Desktop-v$VERSION.jar"
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || exit 2
if [[ "${SKIP_BUILD:-0}" != 1 ]]; then bash "$ROOT/scripts/build_desktop.sh"; fi
[[ -r "$ROOT/desktop/dist/$JAR" ]] || { echo "Missing built JAR $JAR" >&2;exit 2; }
OUT="$ROOT/desktop/native-packages/system-java"
IMAGE="$OUT/ArcMathStudio"
rm -rf -- "$IMAGE"
mkdir -p "$IMAGE/bin" "$IMAGE/lib/app"
cp "$ROOT/desktop/dist/$JAR" "$IMAGE/lib/app/"
cp "$ROOT/desktop/installer/linux/launch-system-java.sh" "$IMAGE/bin/ArcMathStudio"
cp "$ROOT/desktop/installer/linux/"{install-user.sh,uninstall-user.sh,arcmathstudio.svg} "$IMAGE/"
printf '%s\n' "$VERSION" > "$IMAGE/VERSION"
printf 'System Java 17+ desktop/AWT runtime required; Java runtime is not bundled.\n' > "$IMAGE/BUILD_COMPATIBILITY.txt"
"$IMAGE/bin/ArcMathStudio" --self-test
ARCHIVE="$ROOT/desktop/dist/ArcMathStudio_v${VERSION}_Linux_SystemJava_Portable.tar.xz"
tar -C "$OUT" -cf - ArcMathStudio | xz -1 > "$ARCHIVE"
echo "PORTABLE: $ARCHIVE"
if [[ "${PACKAGE_DEB:-1}" = 1 ]]; then
    command -v dpkg-deb >/dev/null || { echo 'dpkg-deb is required for .deb' >&2;exit 2; }
    DIR="$(mktemp -d "$ROOT/desktop/build/deb-system-root.XXXXXX")"
    CHECK="$(mktemp -d "$ROOT/desktop/build/deb-system-check.XXXXXX")"
    trap 'rm -rf -- "$DIR" "$CHECK"' EXIT
    mkdir -p "$DIR/DEBIAN" "$DIR/usr/share/arcmathstudio" "$DIR/usr/bin" "$DIR/usr/share/applications" "$DIR/usr/share/icons/hicolor/scalable/apps"
    cp -a "$IMAGE/." "$DIR/usr/share/arcmathstudio/"
    rm -f "$DIR/usr/share/arcmathstudio/install-user.sh" "$DIR/usr/share/arcmathstudio/uninstall-user.sh"
    ln -s ../share/arcmathstudio/bin/ArcMathStudio "$DIR/usr/bin/arcmathstudio"
    cp "$IMAGE/arcmathstudio.svg" "$DIR/usr/share/icons/hicolor/scalable/apps/arcmathstudio.svg"
    cat > "$DIR/DEBIAN/control" <<CONTROL
Package: arcmathstudio
Version: $VERSION
Section: science
Priority: optional
Architecture: all
Maintainer: ArcMath Studio Project
Depends: openjdk-17-jre | openjdk-21-jre | openjdk-25-jre | default-jre (>= 2:1.17), bash
Description: ArcMath Studio scientific desktop calculator
 Scientific and business calculator with four device-style calculator
 profiles and ArcMath Advanced. Uses an installed Java desktop runtime.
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
    chmod 755 "$DIR" "$DIR/DEBIAN"; chmod g-s "$DIR" "$DIR/DEBIAN"
    chmod 644 "$DIR/DEBIAN/control" "$DIR/usr/share/applications/arcmathstudio.desktop"
    DEB="$ROOT/desktop/dist/arcmathstudio_${VERSION}_all_SystemJava.deb"
    dpkg-deb -Zgzip -z3 --root-owner-group --build "$DIR" "$DEB"
    dpkg-deb --extract "$DEB" "$CHECK"
    "$CHECK/usr/bin/arcmathstudio" --self-test
    dpkg-deb --info "$DEB"
    echo 'PASS: system-Java .deb extracted and launcher self-tested; target package-manager install and GUI not asserted.'
fi
