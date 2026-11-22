#!/usr/bin/env python3
from pathlib import Path
import hashlib
root=Path(__file__).resolve().parent.parent
excluded={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42118_SOURCE_MANIFEST.sha256'}
exclude_folders={'out','android-stub-classes','__pycache__','.gradle','build'}
lines=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines()
seen=set()
for number,line in enumerate(lines,1):
    if len(line)<67 or line[64:66]!='  ':raise SystemExit(f'Bad source-manifest line {number}')
    digest,rel=line[:64],line[66:]
    p=(root/rel).resolve()
    if not p.is_relative_to(root.resolve()) or rel in seen or not p.is_file():
        raise SystemExit(f'Missing/repeated/unsafe manifest file: {rel}')
    seen.add(rel)
    if hashlib.sha256(p.read_bytes()).hexdigest()!=digest:raise SystemExit(f'SHA256 mismatch: {rel}')
actual={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file()
        and not any(part in exclude_folders for part in p.relative_to(root).parts)
        and p.relative_to(root).as_posix() not in excluded
        and p.name not in {'local.properties'}}
if actual!=seen:raise SystemExit('Source inventory mismatch: missing='+str(sorted(actual-seen)[:10])+' extra='+str(sorted(seen-actual)[:10]))
manifest_digest=hashlib.sha256((root/'SOURCE_SHA256SUMS.txt').read_bytes()).hexdigest()
meta=(root/'MANIFEST_SHA256.txt').read_text().splitlines()
if not any(line==manifest_digest+'  SOURCE_SHA256SUMS.txt' for line in meta):
    raise SystemExit('Top-level SHA manifest mismatch')
if (root/'docs/V42118_SOURCE_MANIFEST.sha256').read_text().strip()!=manifest_digest+'  SOURCE_SHA256SUMS.txt':
    raise SystemExit('Secondary manifest mismatch')
print(f'PASS: {len(seen)} v4.21.18 source hashes, full inventory and manifest integrity')
