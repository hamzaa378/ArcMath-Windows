#!/usr/bin/env python3
"""Source and resource verification only; NOT a native APK test."""
from pathlib import Path
from xml.etree import ElementTree as ET
import struct
r=Path(__file__).resolve().parent.parent
main=(r/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
skin=(r/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
math=(r/'app/src/main/java/com/novacalc/app/math/NumberTable.java').read_text()
for text in ('editTableX','tableRangeEditor','tableTypeMenu','tableInsertRow','tableDeleteRow','recalculateTableCells','TableRange.values','case "TOOLS":if(cwProfile)tableTools()'):
    assert text in main,text
for text in ('TABLE_PICK:', 'tableRowsVisible()','if(numberTableOpen){drawNumberTable(c,ink);return;}','String action=downKeyAction;downKeyAction="";', 'send(action);performClick();return true;', 'name.equals("xʸ")'):
    assert text in skin,text
for text in ('public void replaceRow','public void insertRow','public void deleteRow','G_ONLY'):
    assert text in math,text
m=ET.parse(r/'app/src/main/AndroidManifest.xml').getroot()
app=m.find('application');ns='{http://schemas.android.com/apk/res/android}'
assert app.attrib[ns+'icon']=='@mipmap/ic_launcher'
assert app.attrib[ns+'roundIcon']=='@mipmap/ic_launcher_round'
for name in ('ic_launcher','ic_launcher_round'):
    icon=ET.parse(r/f'app/src/main/res/mipmap-anydpi-v26/{name}.xml').getroot()
    assert icon.tag=='adaptive-icon'
    assert icon.find('foreground') is not None
    for density in ('mdpi','hdpi','xhdpi','xxhdpi','xxxhdpi'):
        path=r/f'app/src/main/res/mipmap-{density}/{name}.png'
        with open(path,'rb') as asset:
            assert asset.read(8)==b'\x89PNG\r\n\x1a\n'
            header=asset.read(25)
            width,height=struct.unpack('>II',header[8:16]);assert width in (48,72,96,144,192) and width==height
path=r/'app/src/main/res/drawable-nodpi/ic_launcher_foreground.png'
with open(path,'rb') as asset:
    assert asset.read(8)==b'\x89PNG\r\n\x1a\n'
    header=asset.read(25)
    assert struct.unpack('>II',header[8:16])==(512,512)
    assert header[17]==6 # RGBA PNG
assert 'minSdk 26' in (r/'app/build.gradle').read_text()
print('PASS: TABLE controls, native xʸ key, adaptive icon and API 26 static contracts')
