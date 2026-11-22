#!/usr/bin/env python3
"""Verify every distributed source file, including historical documentation.
UTF-8 decoding is explicit for Windows Python 3.14 CP1252 environments."""
from pathlib import Path
import hashlib
root=Path(__file__).resolve().parent.parent
skip={'out','out-v42120','out-v42121','android-stub-classes','android-stub-classes-v42120',
      'android-stub-classes-v42121','__pycache__','.gradle','build','.git'}
metadata={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42121_SOURCE_MANIFEST.sha256'}
manifest=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines()
seen=set()
for i,line in enumerate(manifest,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Malformed manifest row {i}')
    digest,rel=line[:64],line[66:]
    path=(root/rel).resolve()
    if not path.is_relative_to(root.resolve()) or rel in seen or not path.is_file():
        raise SystemExit(f'Unsafe/duplicate/missing source path {rel}')
    seen.add(rel)
    if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:
        raise SystemExit(f'Source checksum mismatch: {rel}')
actual={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file()
        and not any(part in skip for part in p.relative_to(root).parts)
        and p.relative_to(root).as_posix() not in metadata
        and p.name!='local.properties'}
if seen!=actual:
    raise SystemExit('Source inventory mismatch: '+str((sorted(actual-seen)[:6],sorted(seen-actual)[:6])))
record=hashlib.sha256((root/'SOURCE_SHA256SUMS.txt').read_bytes()).hexdigest()+'  SOURCE_SHA256SUMS.txt'
for rel in ('MANIFEST_SHA256.txt','docs/V42121_SOURCE_MANIFEST.sha256'):
    if record not in (root/rel).read_text(encoding='utf-8').splitlines():
        raise SystemExit('Manifest checksum mismatch: '+rel)
print(f'PASS: {len(seen)} v4.21.21 complete-source SHA-256 hashes and extracted inventory')
