#!/usr/bin/env python3
"""Verify every shipped non-generated source byte and complete source inventory."""
from pathlib import Path
import hashlib
root=Path(__file__).resolve().parent.parent
excluded={'out','android-stub-classes','__pycache__','.gradle','build','.git','node_modules','.pytest_cache'}
meta={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42131_SOURCE_MANIFEST.sha256',
'docs/V42132_SOURCE_MANIFEST.sha256','docs/V42133_SOURCE_MANIFEST.sha256','docs/V42134_SOURCE_MANIFEST.sha256'}
lines=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines();seen=set()
for i,line in enumerate(lines,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Invalid SHA256 row {i}')
    sha,rel=line[:64],line[66:]
    target=(root/rel).resolve()
    if rel in seen or not target.is_relative_to(root.resolve()) or not target.is_file():
        raise SystemExit('Invalid manifest entry: '+rel)
    seen.add(rel)
    if hashlib.sha256(target.read_bytes()).hexdigest()!=sha:raise SystemExit('Checksum mismatch: '+rel)
actual={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file()
   and not any(x in excluded or x.startswith('out-v') or x.startswith('android-stub-classes-v') or x=='tmp-interop' for x in p.relative_to(root).parts)
   and p.relative_to(root).as_posix() not in meta and p.name!='local.properties' and p.suffix!='.class'}
if actual!=seen:raise SystemExit('Inventory mismatch: missing='+str(sorted(actual-seen)[:10])+', excess='+str(sorted(seen-actual)[:10]))
record=hashlib.sha256((root/'SOURCE_SHA256SUMS.txt').read_bytes()).hexdigest()+'  SOURCE_SHA256SUMS.txt'
for rel in ('MANIFEST_SHA256.txt','docs/V42134_SOURCE_MANIFEST.sha256'):
    if record not in (root/rel).read_text(encoding='utf-8').splitlines():raise SystemExit('Manifest SHA mismatch '+rel)
print(f'PASS: {len(seen)} v4.21.34 source-file SHA256 checks and inventory')
