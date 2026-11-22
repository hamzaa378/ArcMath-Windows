#!/usr/bin/env python3
"""Optional independent QR scan; requires opencv-python and NumPy.
Runs the *actual* Java encoder and the actual Advanced graph-transfer formatter.
Does not contact Casio, modify the APK, or claim proprietary ClassPad support.
Run: python scripts/verify_qr_with_opencv.py
"""
from pathlib import Path
import shutil
import subprocess
import tempfile
import sys
try:
    import cv2
    import numpy as np
except ImportError:
    sys.exit('SKIP: install opencv-python and numpy to run independent QR camera-style decode')
root=Path(__file__).resolve().parent.parent
javac=shutil.which('javac')
java=shutil.which('java')
if not javac or not java:
    sys.exit('JDK 17+ with java/javac is required for decoder verification')
math_sources=list((root/'app/src/main/java/com/novacalc/app/math').glob('*.java'))
with tempfile.TemporaryDirectory(prefix='arcmath-qr-decode-') as working:
    tmp=Path(working)
    subprocess.run([javac,'--release','17','-encoding','UTF-8','-d',str(tmp/'classes'),
                    *map(str,math_sources),str(root/'engine-tests/V42133QrFixture.java')],check=True)
    subprocess.run([java,'-cp',str(tmp/'classes'),'V42133QrFixture',str(tmp/'fixtures')],check=True)
    for i in range(6):
        name=f'qr_{i}'
        rows=(tmp/'fixtures'/f'{name}.txt').read_text('ascii').splitlines()
        bits=np.array([[int(c) for c in row] for row in rows],dtype=np.uint8)
        assert bits.shape[0]==bits.shape[1] and bits.shape[0] in (29,61)
        # Four-module quiet zone exactly as the Android ArcMathQrView renderer.
        pixels=(1-np.pad(bits,4,mode='constant',constant_values=0))*255
        pixels=pixels.repeat(10,axis=0).repeat(10,axis=1)
        decoded,points,_=cv2.QRCodeDetector().detectAndDecode(pixels)
        expected=(tmp/'fixtures'/f'{name}.payload').read_text('utf-8')
        if points is None or decoded!=expected:
            raise SystemExit(f'FAIL independent QR decode case {i} (v3/v11, Unicode or limits)')
        print(f'PASS QR {i}: {bits.shape[0]}x{bits.shape[0]}, decoded {len(expected.encode("utf-8"))} UTF-8 bytes exactly')
print('PASS: 6/6 independently decoded app-generated QR payloads; Android camera acceptance and Casio ClassPad interoperability remain unverified.')
