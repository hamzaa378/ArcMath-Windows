#!/usr/bin/env python3
"""Validate an unmodified extracted release, excluding generated output directories."""
import hashlib
from pathlib import Path
root=Path(__file__).resolve().parent.parent
manifest=root/'SOURCE_SHA256SUMS.txt'
expected={}
for line in manifest.read_text(encoding='utf-8').splitlines():
    digest, path=line.split('  ',1)
    expected[path]=digest
ignored={'desktop/build','desktop/dist','desktop/native-packages','hf8-user-data','hf9-user-data','hf10-user-data','.git'}
def skip(p):
    return any(p==x or p.startswith(x+'/') for x in ignored) or p=='SOURCE_SHA256SUMS.txt'
actual={p.relative_to(root).as_posix():p for p in root.rglob('*') if p.is_file() and not skip(p.relative_to(root).as_posix())}
if set(expected)!=set(actual):
    raise SystemExit('Inventory mismatch: missing='+str(sorted(set(expected)-set(actual)))+' extra='+str(sorted(set(actual)-set(expected))))
for path,p in actual.items():
    if hashlib.sha256(p.read_bytes()).hexdigest()!=expected[path]:raise SystemExit('SHA-256 mismatch: '+path)
print(f'PASS: {len(actual)} desktop release files SHA-256 and inventory')
