#!/usr/bin/env python3
"""Static, source-only workflow contracts from fx-991CW official documentation.
Not a compiled Android APK or touchscreen navigation test."""
from pathlib import Path
r=Path(__file__).resolve().parent.parent
main=(r/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
skin=(r/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
distribution=(r/'app/src/main/java/com/novacalc/app/math/DistributionList.java').read_text()
checks={
 'CW distribution type menu': 'showKeyMenu("DISTRIBUTION",CwDistributionMenu.OPTIONS' in main,
 'Binomial / Poisson list / variable choice': 'new String[]{"List","Variable"}' in main,
 'Distribution list 45 rows': 'public static final int MAX_ROWS=45;' in distribution,
 'CW List parameters show N,p,Execute on one LCD': 'showParameterEntry(' in main and 'drawDistributionParameterEntry(' in skin,
 'Distribution list P column': 'leftText(c,"P"' in skin,
 'Distribution list keypad navigation': 'handleDistributionKey(key);return;' in main,
 'Distribution list parameter reentry': 'if(activeDistribution.calculated())distributionParameters();' in main,
 'Distribution edit tools': 'showKeyMenu("DISTRIBUTION • TOOLS",new String[]{"Edit"}' in main and 'new String[]{"Insert Row","Delete All"}' in main,
 'Normal PD/CD remain variable only': 'if(CwDistributionMenu.isNormal(selection)){distributionVariable(kind);return;}' in main,
 'CW inequality degree and sign choices': '"INEQUALITY • DEGREE"' in main and '"INEQUALITY • TYPE"' in main,
 'CW inequality uses coefficient editor': 'showGrid("INEQUALITY • COEFFICIENT "+signs[signIndex]' in main,
 'CW menus hide ES shortcuts': 'if(!cwProfile&&key.length()==1' in main,
 'CW menu left returns to parent': 'if(cwProfile){\n                        if(!menuBackStack.isEmpty())' in main,
 'CW menu text not numbered': 'String text=cw?menuItems[idx]:(idx+1)' in skin,
 'CW Matrix calculation-first and VARIABLE registers': 'case 9:setAnswer("MATRIX • Press VARIABLE to define a matrix");break;' in main and 'if(mode.equals("MATRIX"))matrix();' in main,
 'CW Vector launch starts calculation before register list': 'case 10:' in main and 'VECTOR • Press VARIABLE to define a vector' in main and 'if(mode.equals("VECTOR"))vector();else if(mode.equals("MATRIX"))matrix();else variablesMenu();' in main,
 'CW register dimensions': 'data.length+"×"+data[0].length' in main,
 'CW distribution touch selects row': 'send("DIST_PICK:"+index+":"+column)' in skin,
 'Android 8 minimum': 'minSdk 26' in (r/'app/build.gradle').read_text(),
 'Windows build includes new regression': '& $java -cp $outDir ManualParityV22Test' in (r/'scripts/build_windows.ps1').read_text(),
 'Offline guide has new paths': 'release-v22' in (r/'app/src/main/assets/guide.html').read_text(),
}
for name,good in checks.items():
    if not good:raise AssertionError('FAILED static source contract: '+name)
print(f'PASS: {len(checks)} v2.2 source wiring/manual-path contracts (static only).')
