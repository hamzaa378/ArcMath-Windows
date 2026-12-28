#!/usr/bin/env python3
"""Verify built Windows installer payload and portable ZIP without claiming native execution."""
import argparse, hashlib, pathlib, struct, subprocess, tempfile, zipfile
def digest(path):
    h=hashlib.sha256()
    with path.open('rb') as stream:
        while b:=stream.read(1024*1024):h.update(b)
    return h.hexdigest()
def machine(path):
    with path.open('rb') as f:
        hdr=f.read(64)
        assert hdr[:2]==b'MZ',f'not a PE: {path}'
        f.seek(struct.unpack_from('<I',hdr,0x3c)[0]);hdr=f.read(6)
        assert hdr[:4]==b'PE\0\0',f'bad PE signature: {path}'
        return struct.unpack_from('<H',hdr,4)[0]
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--setup',required=True,type=pathlib.Path);p.add_argument('--image',required=True,type=pathlib.Path)
    p.add_argument('--7zip',default='7z',dest='sevenzip');p.add_argument('--portable',type=pathlib.Path);p.add_argument('--jar',type=pathlib.Path)
    a=p.parse_args();image=a.image.resolve();setup=a.setup.resolve()
    paths=[p.relative_to(image) for p in image.rglob('*') if p.is_file()]
    assert paths,'empty image'
    assert machine(setup) in (0x14c,0x8664),'unexpected NSIS PE architecture'
    javaw=image/'runtime/bin/javaw.exe'
    assert machine(javaw) in (0x14c,0x8664),'unexpected runtime PE architecture'
    with tempfile.TemporaryDirectory(prefix='arcmath-installer-check-') as temp:
        dest=pathlib.Path(temp)
        subprocess.run([a.sevenzip,'x','-y',f'-o{dest}',str(setup)],check=True,stdout=subprocess.DEVNULL)
        for path in paths:
            assert (dest/path).is_file() and digest(dest/path)==digest(image/path),f'payload mismatch: {path}'
        print(f'PASS: Windows NSIS extracted payload {len(paths)}/{len(paths)} SHA-256 matches.')
        if a.jar:
            jars=list((dest/'app').glob('ArcMathStudio-Desktop-v*.jar'))
            assert len(jars)==1 and digest(jars[0])==digest(a.jar), 'installer JAR differs from frozen build'
            print('Installer JAR SHA-256:',digest(jars[0]))
    if a.portable:
        with zipfile.ZipFile(a.portable) as z:
            for path in paths:
                name=(pathlib.PurePosixPath(image.name)/path.as_posix()).as_posix()
                assert hashlib.sha256(z.read(name)).hexdigest()==digest(image/path),f'portable mismatch: {path}'
        print(f'PASS: Windows portable {len(paths)}/{len(paths)} SHA-256 matches.')
    print('Native Windows launch and installation are separate tests; this is payload integrity only.')
if __name__=='__main__':main()
