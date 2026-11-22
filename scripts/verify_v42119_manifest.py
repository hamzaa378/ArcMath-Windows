#!/usr/bin/env python3
"""Source inventory and hashes for v4.21.19; run after extracting the ZIP."""
import hashlib
from pathlib import Path
root=Path(__file__).resolve().parent.parent
skip={'out','android-stub-classes','__pycache__','.gradle','build','.git'}
metadata={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42119_SOURCE_MANIFEST.sha256'}
manifest=root/'SOURCE_SHA256SUMS.txt'
lines=manifest.read_text(encoding='utf-8').splitlines()
seen=set()
for count,line in enumerate(lines,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Invalid manifest line {count}')
    digest,rel=line[:64],line[66:]
    file=(root/rel).resolve()
    if not file.is_relative_to(root.resolve()) or rel in seen or not file.is_file():
        raise SystemExit(f'Unsafe, missing or duplicate manifest path: {rel}')
    seen.add(rel)
    if hashlib.sha256(file.read_bytes()).hexdigest()!=digest:raise SystemExit(f'Checksum mismatch: {rel}')
actual={f.relative_to(root).as_posix() for f in root.rglob('*') if f.is_file()
    and not any(part in skip for part in f.relative_to(root).parts)
    and f.relative_to(root).as_posix() not in metadata and f.name!='local.properties'}
if actual!=seen:raise SystemExit(f'Missing: {sorted(actual-seen)[:8]} / Extra: {sorted(seen-actual)[:8]}')
sha=hashlib.sha256(manifest.read_bytes()).hexdigest()+'  SOURCE_SHA256SUMS.txt'
if sha not in (root/'MANIFEST_SHA256.txt').read_text().splitlines():raise SystemExit('Primary manifest hash mismatch')
if (root/'docs/V42119_SOURCE_MANIFEST.sha256').read_text().strip()!=sha:raise SystemExit('Secondary manifest hash mismatch')
print(f'PASS: {len(seen)} v4.21.19 source hashes and complete inventory')
