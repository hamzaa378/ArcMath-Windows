#!/usr/bin/env python3
from pathlib import Path
import hashlib
root=Path(__file__).resolve().parent.parent
skip={'out','android-stub-classes','__pycache__','.gradle','build','.git'}
metadata={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42131_SOURCE_MANIFEST.sha256','docs/V42132_SOURCE_MANIFEST.sha256','docs/V42133_SOURCE_MANIFEST.sha256'}
lines=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines()
seen=set()
for row,line in enumerate(lines,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Invalid manifest row {row}')
    sha,rel=line[:64],line[66:]
    path=(root/rel).resolve()
    if rel in seen or not path.is_relative_to(root.resolve()) or not path.is_file():raise SystemExit('Bad manifest path '+rel)
    seen.add(rel)
    if hashlib.sha256(path.read_bytes()).hexdigest()!=sha:raise SystemExit('Source checksum mismatch '+rel)
actual={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file()
  and not any(part in skip or part.startswith('out-v') or part.startswith('android-stub-classes-v') for part in p.relative_to(root).parts)
  and p.relative_to(root).as_posix() not in metadata and p.name!='local.properties' and p.suffix!='.class'}
if actual!=seen:raise SystemExit(f'Manifest inventory mismatch: missing={sorted(actual-seen)[:5]}, excess={sorted(seen-actual)[:5]}')
record=hashlib.sha256((root/'SOURCE_SHA256SUMS.txt').read_bytes()).hexdigest()+'  SOURCE_SHA256SUMS.txt'
for rel in ('MANIFEST_SHA256.txt','docs/V42133_SOURCE_MANIFEST.sha256'):
    if record not in (root/rel).read_text(encoding='utf-8').splitlines():raise SystemExit('Manifest SHA mismatch: '+rel)
print(f'PASS: {len(seen)} v4.21.33 source file hashes and inventory')
