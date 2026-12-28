#!/usr/bin/env bash
set -euo pipefail
SOURCE="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
DATA="${XDG_DATA_HOME:-$HOME/.local/share}"
BIN="${XDG_BIN_HOME:-$HOME/.local/bin}"
[[ "$DATA" = /* && "$BIN" = /* && "$DATA" != *$'\n'* && "$BIN" != *$'\n'* ]] || { echo 'Use absolute XDG paths without line breaks.' >&2; exit 2; }
DEST="$DATA/arcmathstudio/app"
MARK="$DEST/.arcmathstudio-install"
LINK="$BIN/arcmathstudio"
DESKTOP="$DATA/applications/arcmathstudio.desktop"
ICON="$DATA/icons/hicolor/scalable/apps/arcmathstudio.svg"
[[ -x "$SOURCE/bin/ArcMathStudio" && -f "$SOURCE/VERSION" && -r "$SOURCE/lib/app/ArcMathStudio-Desktop-v$(tr -d '\r\n' < "$SOURCE/VERSION").jar" ]] || { echo 'Extract the complete ArcMathStudio Linux portable archive first.' >&2; exit 2; }
if [[ "$SOURCE" = "$DEST" ]]; then echo 'Already installed in this location.'; exit 0; fi
if [[ -e "$DEST" || -L "$DEST" ]]; then
    [[ -d "$DEST" && ! -L "$DEST" && -f "$MARK" && "$(cat "$MARK")" = 'ArcMath Studio managed app image' ]] || { echo "Refusing to replace unmanaged directory: $DEST" >&2;exit 2; }
fi
if [[ -e "$LINK" || -L "$LINK" ]]; then
    [[ -L "$LINK" && "$(readlink "$LINK")" = "$DEST/bin/ArcMathStudio" ]] || { echo "Refusing to replace unrelated launcher: $LINK" >&2;exit 2; }
fi
if [[ -e "$DESKTOP" || -L "$DESKTOP" ]]; then
    [[ -f "$DESKTOP" && ! -L "$DESKTOP" ]] && grep -Fxq 'X-ArcMathStudio-Managed=true' "$DESKTOP" || { echo "Refusing to replace unrelated desktop entry: $DESKTOP" >&2;exit 2; }
fi
if [[ -e "$ICON" || -L "$ICON" ]]; then
    [[ -f "$ICON" && ! -L "$ICON" ]] &&
    { cmp -s "$ICON" "$SOURCE/arcmathstudio.svg" || { [[ -f "$MARK" ]] && cmp -s "$ICON" "$DEST/arcmathstudio.svg"; }; } ||
      { echo "Refusing to replace unrelated icon: $ICON" >&2;exit 2; }
fi
mkdir -p "$DATA/arcmathstudio" "$BIN" "$DATA/applications" "$DATA/icons/hicolor/scalable/apps"
stage="$(mktemp -d "$DATA/arcmathstudio/.stage.XXXXXX")"
backup=""
cleanup(){ if [[ -n "$stage" && -d "$stage" ]]; then rm -rf -- "$stage";fi; }
trap cleanup EXIT
cp -a "$SOURCE/." "$stage/"
printf 'ArcMath Studio managed app image\n' > "$stage/.arcmathstudio-install"
# Verify the copied image before replacing a previous managed install.
"$stage/bin/ArcMathStudio" --self-test
if [[ -d "$DEST" ]]; then
    backup="$(mktemp -d "$DATA/arcmathstudio/.old.XXXXXX")"
    rmdir "$backup"; mv "$DEST" "$backup"
fi
if ! mv "$stage" "$DEST"; then
    [[ -z "$backup" ]] || mv "$backup" "$DEST"
    exit 1
fi
stage=""
if [[ -n "$backup" ]]; then rm -rf -- "$backup"; fi
ln -sfn "$DEST/bin/ArcMathStudio" "$LINK"
# Desktop Entry quoting: escape literal percent field codes and special
# characters inside a double-quoted Exec argument.
execpath="$(printf '%s' "$DEST/bin/ArcMathStudio" | sed -e 's/\\/\\\\\\\\/g' -e 's/"/\\\\\"/g' -e 's/\$/\\\\\$/g' -e 's/`/\\\\`/g' -e 's/%/%%/g')"
cat > "$DESKTOP" <<DESKTOP
[Desktop Entry]
Version=1.0
Type=Application
Name=ArcMath Studio
Comment=Scientific and business calculator
Exec="$execpath"
Icon=arcmathstudio
Terminal=false
Categories=Utility;Calculator;
X-ArcMathStudio-Managed=true
DESKTOP
if [[ -f "$DEST/arcmathstudio.svg" ]]; then cp "$DEST/arcmathstudio.svg" "$DATA/icons/hicolor/scalable/apps/arcmathstudio.svg"; fi
command -v update-desktop-database >/dev/null && update-desktop-database "$DATA/applications" || true
printf 'Installed ArcMath Studio: %s\nOpen it from your applications menu, or run %s\nTo uninstall, run %s/uninstall-user.sh\n' "$DEST" "$LINK" "$DEST"
