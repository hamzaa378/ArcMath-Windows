#!/usr/bin/env bash
set -euo pipefail
DATA="${XDG_DATA_HOME:-$HOME/.local/share}"
BIN="${XDG_BIN_HOME:-$HOME/.local/bin}"
[[ "$DATA" = /* && "$BIN" = /* ]] || { echo 'Use absolute XDG paths.' >&2;exit 2; }
DEST="$DATA/arcmathstudio/app"
LINK="$BIN/arcmathstudio"
DESKTOP="$DATA/applications/arcmathstudio.desktop"
[[ -d "$DEST" && ! -L "$DEST" && -f "$DEST/.arcmathstudio-install" && "$(cat "$DEST/.arcmathstudio-install")" = 'ArcMath Studio managed app image' ]] || { echo 'No managed ArcMath Studio user installation found.' >&2;exit 2; }
if [[ -L "$LINK" && "$(readlink "$LINK")" = "$DEST/bin/ArcMathStudio" ]]; then rm -- "$LINK"; fi
if [[ -f "$DESKTOP" && ! -L "$DESKTOP" ]] && grep -Fxq 'X-ArcMathStudio-Managed=true' "$DESKTOP"; then rm -- "$DESKTOP"; fi
# Remove the icon only if it still matches our installed file.
if [[ -f "$DEST/arcmathstudio.svg" && -f "$DATA/icons/hicolor/scalable/apps/arcmathstudio.svg" ]] && cmp -s "$DEST/arcmathstudio.svg" "$DATA/icons/hicolor/scalable/apps/arcmathstudio.svg"; then
    rm -- "$DATA/icons/hicolor/scalable/apps/arcmathstudio.svg"
fi
rm -rf -- "$DEST"
rmdir "$DATA/arcmathstudio" 2>/dev/null || true
command -v update-desktop-database >/dev/null && update-desktop-database "$DATA/applications" || true
echo 'Uninstalled ArcMath Studio. Calculator preferences and saved work were preserved.'
