#!/usr/bin/env python3
"""v3.3 source contracts; they do not simulate Android views or Casio firmware."""
from pathlib import Path
root=Path(__file__).resolve().parent.parent
main=(root/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
cat=(root/'app/src/main/java/com/novacalc/app/math/CatalogModel.java').read_text()
const=(root/'app/src/main/java/com/novacalc/app/math/CwCatalogData.java').read_text()
parser=(root/'app/src/main/java/com/novacalc/app/math/Expression.java').read_text()
ast=(root/'app/src/main/java/com/novacalc/app/math/MathIOEvaluator.java').read_text()
menus=(root/'app/src/main/java/com/novacalc/app/math/PhysicalMenus.java').read_text()
checks={
    'CW CATALOG constants hierarchy': 'return group("Sci Constants",categories)' in cat and '"Universal","Electromagnetic","Atomic&Nuclear","Physico-Chem","Adopted Values","Other"' in const,
    'CW CATALOG conversions hierarchy': 'return group("Unit Conversions",categories)' in cat and '"Length","Area","Volume","Mass","Velocity","Pressure","Energy","Power","Temperature"' in const,
    'no generic CW constant/conversion picker': 'categories.add(constants());' in cat and 'categories.add(conversions());' in cat,
    'CW real probability operator insertion': 'insertion("Permutation(P)","nPr")' in cat and 'insertion("Combination(C)","nCr")' in cat,
    'ES/CW AST permutation-combination precedence': 'take("npr")' in ast and 'take("ncr")' in ast,
    'CW probability RanInt parser': 'case "ranint":' in parser and 'catalogInsert("ranint(")' in main,
    'CW probability Rnd parser': 'case "rnd":' in parser and 'catalogInsert("rnd(")' in main,
    'function restrict during definition': 'CatalogModel.functionInsideDefinition(true)' in main and 'CatalogModel.functionInsideDefinition(false)' in main,
    'function definitions truly undefined when empty': 'if(fFunction!=null&&!fFunction.trim().isEmpty())' in main and 'if(gFunction!=null&&!gFunction.trim().isEmpty())' in main,
    'CW TABLE starts with blank row': 'if(activeNumberTable==null)tableDeleteAll();' in main,
    'CW TABLE AC clears definitions not settings': 'private void clearCWTableOnAC()' in main and 'clearFunctionDefinitions();tableDeleteAll();' in main,
    'CW TABLE distinct Delete key': 'case "DEL":if(cwProfile){tableDeleteRow();}' in main,
    'CW TABLE Edit is two physical entries': 'new String[]{"Insert Row","Delete All"}' in main,
    'CW TABLE Range explicitly Execute': 'activeForm.tableRangeParameters=true;' in main and 'f.spreadsheetFillParameters?"Confirm":"Execute"' in main,
    'CW TABLE blank undefined g column': 'if(definition==null||definition.trim().isEmpty())return "";' in main,
    'CW TABLE change type clears results': 'private void tableTypeMenu()' in main and 'tableType=i;\n            tableDeleteAll();' in main,
    'CW Table Range does not adjust on degree change': 'private void setAngle(Expression.Angle unit)' in main and 'sheet.setAngle(unit);store();setAnswer' in main,
    'CW table state cleared on input-output change': 'if("TABLE".equals(mode)){tableDeleteAll();}' in main,
    'CW functions cleared on MathI/LineI change': 'if(naturalDisplay!=inputNatural)clearFunctionDefinitions();' in main,
    'CW Settings & Data reset clears function definitions': 'if(CwResetPolicy.clearsAppData(kind)){' in main and 'clearFunctionDefinitions();activeNumberTable=null;skin.closeNumberTable();' in main,
    'original CW menu categories retained': '"Calc Settings","System Settings","Reset","Get Started"' in menus,
    'NovaCalc extra TABLE rows opt-in': 'TableDisplayOptions.maximumRows(cwProfile,tableType,enhancedProfile?tableExtendedLimit:0)' in main,
}
for name,success in checks.items():
    if not success:raise AssertionError('FAIL '+name)
    print('PASS:',name)
print('PASS:',len(checks),'v3.3 source integration checks (NOT device screenshots or original firmware verification)')
