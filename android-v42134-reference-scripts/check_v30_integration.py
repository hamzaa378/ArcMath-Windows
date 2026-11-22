#!/usr/bin/env python3
"""v3.1 backward-compatibility and LCD integration contracts. Static, NOT device parity."""
from pathlib import Path
r=Path(__file__).resolve().parent.parent
ui=(r/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
main=(r/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
keys=(r/'app/src/main/java/com/novacalc/app/math/PhysicalKeyMap.java').read_text()
checks={
 'both portrait LCDs enlarged to upper y68':ui.count('lcd.set(27,68,393,261)')==2,
 'original portrait D-pad retained': 'navigation.set(153,270,279,348)' in ui and 'navigation.set(151,270,281,364)' in ui,
 'real math action for power key': 'case "xʸ":templateKey("xʸ");break;' in main,
 'multiplication long-press shortcut retired': 'longPower' not in ui,
 'touch dispatch uses native printed key': 'String action=downKeyAction;downKeyAction="";' in ui and 'send(action);performClick();return true;' in ui,
 'es SHIFT+nPr in physical key map': 'cw ? null : "nPr"' in keys,
 'es SHIFT+nCr in physical key map': 'cw ? null : "nCr"' in keys,
 'es physical MODE=TABLE route': '"BASE-N","EQN","MATRIX","TABLE","VECTOR"' in main,
 "es MODE numeric dispatch": "chooseMode(key.charAt(0)-'1')" in main,
 'CW uses separate HOME': 'private void cwHome()' in main,
 'CW original 13 app order': '"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation","Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"' in main,
 'CW home navigation 3x2': 'int row=i/3,col=i%3' in ui,
 'CW app selected by keys': 'launchCW(skin.selectedHome())' in main,
 'CW tool menu context gated': 'if(mode.equals("TABLE")){tableTools();return;}' in main,
 'CW MENU arrow transitions': 'currentMenu.hasChild(skin.selectedMenuItem())' in main and 'menuChildren' in ui,
 'ES EQN menu exists separately': '"EQN • TYPE"' in main,
 'CW EQN menu exists separately': '"EQUATION"' in main,
 'ES TABLE uses Start End Step': '"f(x)","Start?","End?","Step?"' in main,
 'CW TABLE has Table Type menu': 'private void tableTypeMenu()' in main,
 'strict profiles default to physical rows': 'TableDisplayOptions.maximumRows(true,tableType,enhancedProfile?tableExtendedLimit:0)' in main,
 'extended number table row renderer': 'tableRowsVisible()' in ui,
 'extended distribution row renderer': 'distributionRowsVisible()' in ui,
 'extended statistics row renderer': 'statRowsVisible()' in ui,
 'extended spreadsheet row renderer': 'sheetRowsVisible()' in ui,
 'extended mathbox row renderer': 'mathBoxRowsVisible()' in ui,
 'extended menus row renderer': 'menuRowsVisible()' in ui,
 'extended results row renderer': 'resultsRowsVisible()' in ui,
 'sheet preview rows match renderer': 'int rows=skin.visibleSheetRows();String[][] values=new String[rows][5]' in main,
 'number table touch uses same rows': 'visualRow<tableRowsVisible()' in ui,
 'stats table touch uses same rows': 'row<statRowsVisible()' in ui,
 'sheet touch uses same rows': 'row<sheetRowsVisible()' in ui,
 'sheet tapped-cell info follows selection': 'send("SHEET_SELECT")' in ui and 'case "SHEET_SELECT":refreshSheetPreview();return;' in main,
 'mathbox touch uses same rows': 'row<mathBoxRowsVisible()' in ui,
 'distribution touch uses same rows': 'row<distributionRowsVisible()' in ui,
 'menu touch uses same rows': 'row<menuRowsVisible()' in ui,
 'original spreadsheet row count not changed':'Math.min(44,sheetRow+1)' in ui,
 'Android API26 is minimum':'minSdk 26' in (r/'app/build.gradle').read_text(),
 "current release version": "versionName '4.18.4'" in (r/"app/build.gradle").read_text(),
}
for title,passed in checks.items():
 if not passed:raise AssertionError('FAIL: '+title)
print('PASS:',len(checks),'v3.1 integration contracts (STATIC checks, not real-device tests)')
