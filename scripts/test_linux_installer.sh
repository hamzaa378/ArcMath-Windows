#!/usr/bin/env bash
# Non-destructive extracted portable installer test, synthetic XDG home.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
ARCHIVE="${1:-$ROOT/desktop/dist/ArcMathStudio_v${VERSION}_Linux_$(uname -m)_Portable.tar.xz}"
[[ -f "$ARCHIVE" ]] || { echo "Missing portable archive: $ARCHIVE" >&2;exit 2; }
TMP="$(mktemp -d "$ROOT/desktop/build/linux-install-check.XXXXXX")"
trap 'rm -rf -- "$TMP"' EXIT
mkdir -p "$TMP/source" "$TMP/home"
tar -xf "$ARCHIVE" -C "$TMP/source"
export HOME="$TMP/home" XDG_DATA_HOME="$TMP/home/data space %" XDG_BIN_HOME="$TMP/home/bin space" XDG_CONFIG_HOME="$TMP/home/config"
APP="$TMP/source/ArcMathStudio"
DEST="$XDG_DATA_HOME/arcmathstudio/app"
mkdir -p "$XDG_CONFIG_HOME/arcmathstudio"
printf 'preserve user work\n' > "$XDG_CONFIG_HOME/arcmathstudio/desktop-state.properties"
"$APP/install-user.sh"
[[ -x "$DEST/bin/ArcMathStudio" && "$(readlink "$XDG_BIN_HOME/arcmathstudio")" = "$DEST/bin/ArcMathStudio" ]]
"$XDG_BIN_HOME/arcmathstudio" --self-test
if command -v desktop-file-validate >/dev/null; then desktop-file-validate "$XDG_DATA_HOME/applications/arcmathstudio.desktop"; fi
grep -Fqx 'X-ArcMathStudio-Managed=true' "$XDG_DATA_HOME/applications/arcmathstudio.desktop"
grep -Fqx 'Icon=arcmathstudio' "$XDG_DATA_HOME/applications/arcmathstudio.desktop"
"$APP/install-user.sh"
"$DEST/uninstall-user.sh"
[[ ! -e "$DEST" && ! -L "$XDG_BIN_HOME/arcmathstudio" && ! -e "$XDG_DATA_HOME/applications/arcmathstudio.desktop" ]]
grep -Fqx 'preserve user work' "$XDG_CONFIG_HOME/arcmathstudio/desktop-state.properties"
mkdir -p "$DEST"
printf 'unrelated\n' > "$DEST/do-not-remove"
if "$APP/install-user.sh"; then echo 'FAIL: unmanaged directory was not rejected' >&2;exit 1;fi
grep -Fqx 'unrelated' "$DEST/do-not-remove"
echo 'PASS: extracted archive, non-root installation/upgrade/uninstall, launcher, menu entry, preservation and unmanaged-directory guard.'
