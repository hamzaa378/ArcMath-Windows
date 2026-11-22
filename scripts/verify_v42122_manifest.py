#!/usr/bin/env python3
from pathlib import Path
import hashlib
root=Path(__file__).resolve().parent.parent
skip={'out','out-v42120','out-v42121','out-v42122','android-stub-classes',
      'android-stub-classes-v42120','android-stub-classes-v42121','android-stub-classes-v42122',
      '__pycache__','.gradle','build','.git'}
metadata={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42122_SOURCE_MANIFEST.sha256'}
manifest=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines()
seen=set()
for row,line in enumerate(manifest,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Malformed manifest row {row}')
    sha,path=line[:64],line[66:]
    candidate=(root/path).resolve()
    if not candidate.is_relative_to(root.resolve()) or path in seen or not candidate.is_file():
        raise SystemExit(f'Unsafe/duplicate/missing path: {path}')
    seen.add(path)
    if hashlib.sha256(candidate.read_bytes()).hexdigest()!=sha:
        raise SystemExit(f'Source checksum mismatch: {path}')
actual={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file()
        and not any(part in skip for part in p.relative_to(root).parts)
        and p.relative_to(root).as_posix() not in metadata
        and p.name!='local.properties'}
if actual!=seen:raise SystemExit('Inventory mismatch: '+str((sorted(actual-seen)[:6],sorted(seen-actual)[:6])))
record=hashlib.sha256((root/'SOURCE_SHA256SUMS.txt').read_bytes()).hexdigest()+'  SOURCE_SHA256SUMS.txt'
for filename in ('MANIFEST_SHA256.txt','docs/V42122_SOURCE_MANIFEST.sha256'):
    if record not in (root/filename).read_text(encoding='utf-8').splitlines():
        raise SystemExit('Manifest checksum mismatch: '+filename)
print(f'PASS: {len(seen)} v4.21.22 complete-source SHA-256 hashes and extracted inventory')
