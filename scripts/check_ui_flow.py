#!/usr/bin/env python3
"""Static wiring audit for launcher/SHIFT/LCD menus (not device interaction)."""
from pathlib import Path
root=Path(__file__).resolve().parent.parent
main=(root/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
skin=(root/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
math=(root/'app/src/main/java/com/novacalc/app/math/PhysicalKeyMap.java').read_text()
windows=(root/'scripts/build_windows.ps1').read_text()
assert main.count('skin.showProfileChooser()')>=2
assert 'if(key.startsWith("PROFILE:"))' in main
assert 'if(skin.isMenuOpen())' in main
assert 'if(activeForm!=null){handleFormKey(key);return;}' in main
assert 'private void handleFormKey(String key)' in main
assert 'private void formCatalog()' in main and 'private void catalog()' in main
assert 'CatalogModel.root(mode,cwProfile,statTable!=null&&statTable.paired)' in main and 'showCatalogNode(' in main
assert 'case "CATALOG":catalog();return;' in main
assert 'case "FORMAT":formatMenu();return;' in main
assert 'private void statisticsCatalogValue(String name)' in main
assert 'private void defineFunction(boolean f)' in main
assert 'private void showKeyMenu(' in main
assert 'private void endForm()' in main
assert 'case "sin": return "asin(";' in math
assert 'case "tan": return "atan(";' in math
assert 'case "×10ˣ": return cw ? "z" : "π";' in math
assert 'case "7": return cw ? "π" : null;' in math
assert 'case "8": return cw ? "exp(1)" : null;' in math
assert 'pen.setTextAlign(Paint.Align.LEFT)' in skin
assert 'float legendBaseline=k.area.top+(wide?11.8f:14.8f);' in skin and 'PhoneTypography.legendSize' in skin
assert 'if(profileChooser&&powered){drawChooser(' in skin
assert 'if(menuOpen){drawMenu(c,ink);return;}' in skin
assert 'if(entryOpen){drawEntry(c,ink);return;}' in skin
assert 'if(infoOpen){drawInfo(c,ink);return;}' in skin
assert 'orientation|screenSize|keyboardHidden' in (root/'app/src/main/AndroidManifest.xml').read_text()
assert 'setContentView(skin);' in main
assert 'wrapper \'--gradle-version\'' not in windows
assert "versionName '4.18.0'" in (root/'app/build.gradle').read_text()
assert 'case "RCL":if(cwProfile)recall();else beginEsMemory("RCL");' in main
assert 'case "RCL":if(cwProfile)saveMemory();else beginEsMemory("STO");' in main
assert 'private void esSetup()' in main and 'private void cwSettings()' in main
assert 'private void cwCalcSettings()' in main and 'private void cwSystemSettings()' in main
assert 'private void handleStatisticKey(String key)' in main
assert 'skin.showStatistics(statTable);' in main
assert 'private void variableActions(String label)' in main
assert 'menuBackStack.pop()' in main
assert 'key.equals("AC")||key.equals("ON")' in main
assert 'fg=cw?WHITE:GOLD;' in skin and 'fg=PINK;' in skin
assert 'Color.rgb(217,181,85)' in skin
assert 'case "4": return cw ? "a" : null;' in math
assert 'case "×10ˣ": return cw ? "z" : "π";' in math
assert 'naturalDisplay&&drawNaturalMath(c,expression,ink)' in skin
print(f'PASS: {sum(line.lstrip().startswith("assert ") for line in Path(__file__).read_text().splitlines())} static launcher, SHIFT, LCD menu/form, full-screen, rotation and build-script assertions')
print('NOTE: Not a device/emulator UI test.')

# v1.7 physical-style editor and app register source contracts
assert 'private void matrixSize(String name)' in main
assert 'private void cwMatrixSizeEditor(String name,int rows,int cols)' in main and '"Rows  "+rows,"Columns  "+cols,"Confirm"}' in main
assert 'private void vectorOperations()' in main
assert 'VectorExpression.evaluate(' in main
assert 'MatrixExpression.evaluate(' in main
assert 'if(cwCoefficientGrid()){' in main and 'g.clearAll();skin.refreshGrid();return;' in main
assert 'new CalculatorGrid(1,headings)' in main
assert 'g.firstVisibleColumn(shown)' in skin
assert 'showGrid(name+" • VECTOR EDITOR"' in main
print('PASS: 9 v1.7 coefficient, register, expression and AC-key source contracts')
