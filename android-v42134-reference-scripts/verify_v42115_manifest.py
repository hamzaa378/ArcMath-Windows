#!/usr/bin/env python3
"""Verify packaged source snapshot without requiring external directories."""
from pathlib import Path
from hashlib import sha256
import sys
root=Path(__file__).resolve().parents[1]
manifest=root/'SOURCE_SHA256SUMS.txt'
entries={}
for line in manifest.read_text(encoding='utf-8').splitlines():
    if '  ' not in line:sys.exit('Invalid manifest record')
    checksum,relative=line.split('  ',1)
    if relative in entries:sys.exit('Duplicate manifest path')
    entries[relative]=checksum
for relative,expected in entries.items():
    p=root/relative
    if not p.is_file():sys.exit(f'Missing file: {relative}')
    if sha256(p.read_bytes()).hexdigest()!=expected:sys.exit(f'Content hash mismatch: {relative}')
print(f'PASS: {len(entries)} v4.21.15 packaged source hashes verified')
