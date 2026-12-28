#!/usr/bin/env bash
set -euo pipefail
image="${1:?pass path to native Linux app-image}"
command -v readelf >/dev/null || { echo 'readelf from binutils is required for measured GLIBC dependencies' >&2;exit 2; }
versions="$(find "$image" -type f \( -name 'ArcMathStudio' -o -name '*.so' -o -name '*.so.*' -o -path '*/runtime/bin/*' \) -print0 |
 while IFS= read -r -d '' file; do
    readelf --version-info "$file" 2>/dev/null || true
 done | grep -Eo 'GLIBC_[0-9]+\.[0-9]+(\.[0-9]+)?' | sed 's/GLIBC_//' | sort -Vu)"
[[ -n "$versions" ]] || { echo 'Cannot determine glibc minimum from native image' >&2;exit 2; }
printf '%s\n' "$versions" | tail -n1
