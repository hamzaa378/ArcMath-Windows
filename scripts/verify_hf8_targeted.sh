#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
bash "$ROOT/scripts/build_desktop.sh"
python3 "$ROOT/scripts/test_desktop.py" --compile-all "$@"
