#!/usr/bin/env python3
from pathlib import Path
import hashlib
root=Path(__file__).resolve().parent.parent
lines=(root/'SOURCE_SHA256SUMS.txt').read_text(encoding='utf-8').splitlines()
seen=set()
for index,line in enumerate(lines,1):
    if len(line)<67 or line[64:66]!='  ': raise SystemExit(f'Bad manifest row {index}')
    digest,rel=line[:64],line[66:]
    target=(root/rel).resolve()
    if not target.is_relative_to(root.resolve()) or rel in seen or not target.is_file():
        raise SystemExit(f'Missing, repeated or unsafe manifest path {rel}')
    seen.add(rel)
    if hashlib.sha256(target.read_bytes()).hexdigest()!=digest:
        raise SystemExit(f'SHA256 mismatch: {rel}')
excluded={'SOURCE_SHA256SUMS.txt','MANIFEST_SHA256.txt','docs/V42116_SOURCE_MANIFEST.sha256'}
actual={str(path.relative_to(root)).replace('\\','/') for path in root.rglob('*') if path.is_file()
        and not any(part in {'out','android-stub-classes','__pycache__'} for part in path.relative_to(root).parts)
        and str(path.relative_to(root)).replace('\\','/') not in excluded}
if seen!=actual:
    raise SystemExit(f'Manifest inventory mismatch: missing={sorted(actual-seen)[:6]}, extra={sorted(seen-actual)[:6]}')
print(f'PASS: {len(seen)} v4.21.16 source hashes and complete file inventory')
