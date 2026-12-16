#!/usr/bin/env bash
set -euo pipefail
exec bash "$(dirname "$0")/verify_hf9_targeted.sh" "$@"
