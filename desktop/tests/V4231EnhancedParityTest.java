package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.Complex;
import com.novacalc.app.math.Expression;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Native desktop state and Android Enhanced v4.18.3 menu-contract checks. */
public final class V4231EnhancedParityTest {
    static int assertions;
    static void check(boolean value,String reason){assertions++;if(!value)throw new AssertionError(reason);}
    public static void main(String[] args) throws Exception {
        check(EnhancedTools.ROOT.length==11,"Enhanced tools include the Android math workbench");
        check(EnhancedTools.DISPLAY.length==5,"Android five display controls");
        check(EnhancedTools.CALCULATE.length==4,"CALC/Graph menu");
        check(EnhancedTools.SPREADSHEET.length==3,"Spreadsheet extras menu");
        check(EnhancedTools.COMPLEX.length==3,"Complex extras menu");
        check(EnhancedTools.MATHBOX.length==2,"Math Box extras menu");
        check(Arrays.equals(DesktopModel.CW_APPS,new String[]{"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation","Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"}),"Android 13 apps");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        for(int i=0;i<105;i++){m.setInput(Integer.toString(i));m.evaluate();}
        check(m.history().size()==100,"History exactly 100, as Android");
        check(m.history().get(0).expression.equals("104"),"Newest first");
        check(m.history().get(99).expression.equals("5"),"Oldest retained entry");
        m.home();check(m.history().size()==100,"Enhanced HOME retains history");
        m.restoreHistoryExpression(3);
        check(m.input().equals("101")&&m.mode().equals("Calculate"),"History restoration returns to AST editor");
        m.setEnhancedLcdFontChoice(2);m.setEnhancedTableVisibleRows(8);m.setEnhancedShiftLegendChoice(0);m.setEnhancedTableLimit(500);
        check(m.tableLimit(0)>=100,"Enhanced extended Table capacity");
        Path save=Files.createTempFile("novacalc-enhanced-parity-",".properties");
        try{
            DesktopStateStore store=new DesktopStateStore(save);store.save(m);
            DesktopModel loaded=new DesktopModel();check(store.load(loaded),"Saved file loaded");
            check(loaded.enhanced(),"Enhanced restored");
            check(loaded.enhancedLcdFontChoice()==2,"LCD font setting restored");
            check(loaded.enhancedTableVisibleRows()==8,"Table row preference restored");
            check(loaded.enhancedShiftLegendChoice()==0,"Shift legend setting restored");
            check(loaded.enhancedTableLimit()==500,"Extended limit restored");
            // Invalid optional preferences must never brick a legitimate state file.
            String content=Files.readString(save);
            content=content.replace("enhanced.tableVisibleRows=8","enhanced.tableVisibleRows=7");
            Files.writeString(save,content);
            DesktopModel corrupt=new DesktopModel();
            check(store.load(corrupt),"Malformed optional row preference does not break load");
            check(corrupt.enhancedTableVisibleRows()==0,"Invalid table row preference falls back to Auto");
        }finally{Files.deleteIfExists(save);}
        m.selectMode("Spreadsheet");
        AndroidModeFlow sheet=new AndroidModeFlow(m);
        sheet.sheet().put("B1","=A1+1");
        sheet.enhancedCopyFill();
        check(sheet.stage()==AndroidModeFlow.Stage.MENU,"Enhanced Copy/Fill on LCD");
        sheet.press("MENU_PICK:0");
        check(sheet.stage()==AndroidModeFlow.Stage.FORM,"Copy uses original Android form stage");
        sheet.press("EXE");sheet.press("EXE");
        check(sheet.stage()==AndroidModeFlow.Stage.SHEET,"Copy returns to Spreadsheet");
        check(sheet.sheet().get("B2").equals("=A2+1"),"Relative references shifted by Android SheetMath");
        sheet.enhancedCopyFill();sheet.press("MENU_PICK:1");
        check(sheet.stage()==AndroidModeFlow.Stage.FORM,"Fill uses original Android form stage");
        sheet.press("EXE");sheet.press("EXE");
        check(sheet.stage()==AndroidModeFlow.Stage.SHEET,"Fill returns to Spreadsheet");
        check(sheet.sheet().get("B5").equals("=A5+1"),"Fill relative formulas in shared sheet");
        m.switchCalculatorProfile(CalculatorProfile.CW);
        check(m.history().isEmpty(),"Profile swap clears Enhanced history");
        check(m.modes().length==13&&m.tableLimit(0)<500,"CW original table cap restored");
        boolean rejected=false;try{m.setEnhancedTableLimit(500);}catch(IllegalStateException ex){rejected=true;}
        check(rejected,"CW cannot enable extended cap");
        m.switchCalculatorProfile(CalculatorProfile.ES);
        check(m.modes().length==8,"ES eight original modes");
        rejected=false;try{m.setEnhancedLcdFontChoice(2);}catch(IllegalArgumentException ex){rejected=true;}
        check(rejected,"ES cannot change Enhanced settings");
        check(Math.abs(Expression.eval("sin(30)",Expression.Angle.DEG,m.variables()).re-0.5)<1e-12,"Same original AST trigonometry");
        System.out.println("PASS: "+assertions+" Enhanced state, Android tool contract, persistence and profile isolation checks");
    }
}
