#!/usr/bin/env python3
"""Static integration assertions; complements the executing Java engine tests."""
from pathlib import Path
root=Path(__file__).resolve().parent.parent
main=(root/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
skin=(root/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
sheet=(root/'app/src/main/java/com/novacalc/app/math/SheetMath.java').read_text()
layout=(root/'app/src/main/java/com/novacalc/app/math/NaturalMathLayout.java').read_text()
checks={
    'sheet editor starts from first digit': 'beginSheetCellEntry(key)' in main,
    'CW TOOLS menu includes Auto Calc': all(s in main for s in ('"Auto Calc"','"Show Cell"','"Recalculate"')),
    'CW copy enters paste standby': 'case 4:beginSheetPaste(false)' in main,
    'CW cut enters paste standby': 'case 5:beginSheetPaste(true)' in main,
    'CW EXE pastes': 'pasteSelectedSheetCell();' in main,
    'sheet copies via relative references': 'sheet.copy(sheetPasteFrom,destination)' in main,
    'sheet cuts with preserved references': 'sheet.cut(sheetPasteFrom,destination)' in main,
    'paste can be canceled': 'cancelSheetPaste()' in main,
    'on-screen paste instruction': 'sheetPastePrompt' in skin,
    'spreadsheet computed preview honors cache': 'sheet.displayed(cell)' in main,
    'selected cell Show Cell formula setting': 'sheetShowFormula' in main,
    'manual recalc operation': 'sheet.recalculate()' in main,
    'original CW memory limit': 'MEMORY_BYTES=1700' in sheet,
    'ten-digit constant normalization': 'new MathContext(10,RoundingMode.HALF_UP)' in sheet,
    'command-aware input length': 'inputBytes(value)>49' in sheet,
    'infix tokens before superscripts': 'infix(source.charAt(next))' in layout,
    'table type clears generated rows': 'tableType=i;\n            tableDeleteAll()' in main,
    'TABLE range resets when switching apps': 'if("TABLE".equals(mode)&&index!=4)' in main,
    'Android 8 minimum configured': 'minSdk 26' in (root/'app/build.gradle').read_text(),
    'Android launcher icon retained': (root/'app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml').exists(),
}
for name,passed in checks.items():
    if not passed:raise AssertionError('FAIL: '+name)
print('PASS:',len(checks),'source-integration contracts; static checks are not Android runtime tests')
