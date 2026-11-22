#!/usr/bin/env python3
from pathlib import Path
root=Path(__file__).resolve().parent.parent
ui=(root/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
a=(root/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
km=(root/'app/src/main/java/com/novacalc/app/math/PhysicalKeyMap.java').read_text()
checks={
 'thirteen app pictograms': 'private static final int HOME_ICON_COUNT=13' in ui and 'case 12: // Math Box' in ui,
 'no HOME unicode placeholder array': 'private static final String[] SYMBOLS=' not in ui,
 'fraction key draw, not ASCII': 'case "a b/c":{' in ui and 'drawShiftFraction' in ui,
 'square root and powers': all(x in ui for x in ('case "√":{','case "xʸ":{','case "x²":{','case "log□":{')),
 'CW main controls': all(x in ui for x in ('cw("SETTINGS","SETTINGS"','cw("VARIABLE","VARIABLE"','cw("FUNCTION","FUNCTION"','cw("CATALOG","CATALOG"')),
 'large default gold legends': 'private int alternateLabelSize=2;' in a and 'PhoneTypography.legendSize(wide,alternateLabelSize,phoneLabelScale)' in ui,
 'LCD text setting': 'private void lcdFontMenu()' in a and 'skin.setLcdTypeScale(lcdFontChoice);' in a,
 'preserve back highlight': 'skin.setMenuSelection(previous.selectedIndex);' in a,
 'actual fraction key actions remain': 'session.fraction()' in a and 'mixedFractionKey()' in a and 'MathTemplateTree.Kind.FRACTION' in a,
 'original CW icon page order': '"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation"' in ui,
 'density/hitbox alignment': '(y-lcd.top-38)/menuRowHeight()' in ui and 'top=lcd.top+38+i*menuRowHeight()' in ui,
 'QR is not represented as implemented': 'QR graph handoff not yet implemented' not in a and 'NovaCalc • Offline Plot' in a,
}
for label,ok in checks.items():
 if not ok:raise AssertionError('FAIL: '+label)
 print('PASS:',label)
print('PASS:',len(checks),'source UI contracts (NOT physical screenshot comparison)')
