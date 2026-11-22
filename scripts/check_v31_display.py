#!/usr/bin/env python3
"""Static v3.1 wiring checks; not hardware pixel/interaction tests."""
from pathlib import Path
r=Path(__file__).resolve().parent.parent
main=(r/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
ui=(r/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
range_src=(r/'app/src/main/java/com/novacalc/app/math/TableRange.java').read_text()
menus=(r/'app/src/main/java/com/novacalc/app/math/PhysicalMenus.java').read_text()
checks={
  "CW SETTINGS top menu original 4 items": '"Calc Settings","System Settings","Reset","Get Started"' in menus,
  "CW SETTINGS dedicated physical key": 'cw("SETTINGS","SETTINGS"' in ui and 'cw("VARIABLE","VARIABLE"' in ui,
  "CW SETTINGS not swallowed by TABLE": 'key.equals("SETTINGS")&&!skin.isHomeOpen()' in main,
  "CW original calculation settings ordered": '"Input/Output","Angle Unit","Number Format","Engineer Symbol"' in menus,
  "CW original system settings ordered": '"Contrast","Auto Power Off","MultiLine Font","NovaCalc Display & Controls"' in menus,
  "NovaCalc controls clearly labelled": '"NovaCalc • DISPLAY & CONTROLS"' in main,
  "ES uses SHIFT-MODE extensions": '"NovaCalc Display & Controls"' in main and 'private void esMoreSettings()' in main,
  "five selectable row preferences": 'new int[]{0,4,6,8,10}' in main,
  "extended 100,250,500 capacity": 'new int[]{0,100,250,500}' in main,
  "persisted density": 'putInt("tableVisibleRows",tableVisibleRows)' in main,
  "persisted SHIFT text": 'putInt("alternateLabelSize",i)' in main,
  "LCD increased and headers condensed": ui.count('lcd.set(27,68,393,261)')==2,
  "table renderer uses dynamic row height": 'bodyH=Math.min(23f,(lcd.bottom-top-44f)/count)' in ui,
  "touch and renderer use same height": 'rowH=Math.min(23f,(lcd.bottom-(lcd.top+25f)-44f)/tableRowsVisible())' in ui,
  "numeric table physical limits unchanged": 'return type==NumberTable.BOTH?30:45;' in range_src,
  "distinct physical versus extended math cap": 'TableDisplayOptions.maximumRows(cwProfile,tableType,tableExtendedLimit)' in main,
  "larger shifted legends": 'PhoneTypography.legendSize(wide,alternateLabelSize,phoneLabelScale)' in ui,
  "raised keycaps": 'float capTop=k.area.top+topPad'  in ui,
  "reset branches do not merge": 'confirmCWReset(false,false)' in main and 'confirmCWReset(true,true)' in main,
  "auto off enforces selected delay": 'autoPowerOffMinutes*60_000L' in main,
  "Android 8 baseline": 'minSdk 26' in (r/'app/build.gradle').read_text(),
  "release version": "versionName '4.18.0'" in (r/'app/build.gradle').read_text()
}
for name,success in checks.items():
    if not success:raise AssertionError('FAILED '+name)
print(f'PASS: {len(checks)} v3.2-compatible settings, TABLE and skin wiring contracts (STATIC)')
