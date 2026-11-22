#!/usr/bin/env python3
"""Verify all user-supplied Android v4.18.3 baseline source files are still exact."""
import hashlib
from pathlib import Path
ROOT=Path(__file__).resolve().parent.parent
manifest=ROOT/'desktop/docs/V4183_ANDROID_BASELINE_SHA256.txt'
checked=0
for line in manifest.read_text(encoding='utf-8').splitlines():
    if not line or line.startswith('#'):continue
    digest, rel=line.split('  ', 1)
    path=ROOT/rel
    if not path.is_file():raise SystemExit(f'MISSING baseline source: {rel}')
    if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:
        raise SystemExit(f'MODIFIED Android baseline source: {rel}')
    checked+=1
print(f'PASS: {checked} Android v4.18.3 baseline source files byte-identical')
