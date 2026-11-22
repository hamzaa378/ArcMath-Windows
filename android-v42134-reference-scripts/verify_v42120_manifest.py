#!/usr/bin/env python3
"""Independently verify complete extracted source against the v4.21.20 inventory."""
import hashlib
from pathlib import Path
root=Path(__file__).resolve().parent.parent
skip={'out','out-v42120','android-stub-classes','android-stub-classes-v42120','__pycache__','.gradle','build','.git'}
metadata={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42120_SOURCE_MANIFEST.sha256',
          'docs/V42119_SOURCE_MANIFEST.sha256'}
lines=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines()
seen=set()
for number,line in enumerate(lines,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Invalid manifest line {number}')
    digest,rel=line[:64],line[66:]
    path=(root/rel).resolve()
    if not path.is_relative_to(root.resolve()) or rel in seen or not path.is_file():
        raise SystemExit(f'Unsafe/missing/duplicate path: {rel}')
    seen.add(rel)
    if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:
        raise SystemExit(f'Checksum mismatch: {rel}')
actual={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file()
        and not any(part in skip for part in p.relative_to(root).parts)
        and p.relative_to(root).as_posix() not in metadata and p.name!='local.properties'}
if seen!=actual:raise SystemExit(f'Files unaccounted for: missing={sorted(actual-seen)[:6]}, unexpected={sorted(seen-actual)[:6]}')
record=hashlib.sha256((root/'SOURCE_SHA256SUMS.txt').read_bytes()).hexdigest()+'  SOURCE_SHA256SUMS.txt'
for file in ('MANIFEST_SHA256.txt','docs/V42120_SOURCE_MANIFEST.sha256'):
    if record not in (root/file).read_text(encoding='utf-8').splitlines():
        raise SystemExit('Manifest hash invalid: '+file)
print(f'PASS: {len(seen)} v4.21.20 source hashes and complete extracted inventory')
