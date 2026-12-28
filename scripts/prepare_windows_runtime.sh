#!/usr/bin/env bash
# Fetch exactly the audited BellSoft Liberica desktop runtime, with a pinned
# official metadata SHA-1 plus locally verified archive SHA-256.
set -euo pipefail
DEST="${1:?usage: prepare_windows_runtime.sh destination}"
mkdir -p "$DEST"
DEST="$(cd "$DEST" && pwd)"
NAME='bellsoft-jre17.0.21.1+5-windows-amd64.zip'
URL='https://github.com/bell-sw/Liberica/releases/download/17.0.21.1%2B5/bellsoft-jre17.0.21.1%2B5-windows-amd64.zip'
ARCHIVE="$DEST/$NAME"
if [[ ! -f "$ARCHIVE" ]]; then
  curl --fail --location --retry 3 --output "$ARCHIVE.part" "$URL"
  mv "$ARCHIVE.part" "$ARCHIVE"
fi
(cd "$DEST"; printf '%s  %s\n' '070b83ca4749024a830ac89b38ed8bc60b24b6e2' "$NAME" | sha1sum -c - >&2
 printf '%s  %s\n' '2854d14ba6df97750198a9dadaef2b2b3a7f7cc26a18b5d0116b38bf26050793' "$NAME" | sha256sum -c - >&2)
unzip -q -o "$ARCHIVE" -d "$DEST"
RUNTIME="$DEST/jre-17.0.21.1"
[[ -f "$RUNTIME/bin/javaw.exe" && -f "$RUNTIME/bin/awt.dll" && -f "$RUNTIME/lib/modules" ]]
printf '%s\n' "$RUNTIME"
