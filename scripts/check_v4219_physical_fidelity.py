from pathlib import Path
import hashlib, sys
ROOT=Path(__file__).resolve().parent.parent
# Fixed source SHA256 values captured from v4.21.8.1, where practical tools
# had been removed from physical modes. No external source tree is required.
EXPECTED={}
for line in (ROOT/'docs/V4219_PHYSICAL_MODE_HASHES.sha256').read_text(encoding='utf-8').splitlines():
    sha,path=line.split('  ',1)
    EXPECTED[path]=sha
for rel,expected in EXPECTED.items():
    data=(ROOT/rel).read_bytes()
    actual=hashlib.sha256(data).hexdigest()
    if actual!=expected:sys.exit('FAIL: physical mode source unexpectedly changed: '+rel)
print('PASS: '+str(len(EXPECTED))+' historical physical key/engine source hashes remain byte-identical to v4.21.8.1')
main=(ROOT/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text(encoding='utf-8')
skin=(ROOT/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text(encoding='utf-8')
assert 'activeForm!=null && enhancedProfile' in main
assert 'if(enhancedProfile&&entryOpen' in skin
assert 'if(!enhancedProfile || calculatorProfile!=CalculatorProfile.ENHANCED)return;' in main
assert 'NOVACALC_QUICK_TOOLS' not in skin
print('PASS: Advanced input/tool gates remain restricted from physical profiles')
