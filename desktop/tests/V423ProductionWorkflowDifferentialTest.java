package com.novacalc.desktop;

import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.Arrays;

/** Tests new v4.23 workflows against actual Android production MainActivity.onKey.
 * JVM Android stubs test behavior only, not Android pixels or OS integration.
 */
public final class V423ProductionWorkflowDifferentialTest {
    private static int assertions;
    private static void check(boolean b,String why){assertions++;if(!b)throw new AssertionError(why);}
    private static Object field(Object instance,String name)throws Exception {
        Field f=instance.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(instance);
    }
    private static class Android {
        final MainActivity activity=new MainActivity();
        final CalculatorSkin skin;
        Android(String profile)throws Exception {
            Method create=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            create.setAccessible(true);create.invoke(activity,new Object[]{null});
            skin=(CalculatorSkin)field(activity,"skin");key("PROFILE:"+profile);
        }
        void key(String key)throws Exception{
            Method method=MainActivity.class.getDeclaredMethod("onKey",String.class);
            method.setAccessible(true);
            try{method.invoke(activity,key);}catch(InvocationTargetException failure){throw new AssertionError("Android key "+key,failure.getCause());}
        }
    }
    private static void spreadsheet(String profile)throws Exception {
        Android android=new Android(profile);android.key("APP:3");
        SheetMath actual=(SheetMath)field(android.activity,"sheet");
        DesktopModel state=new DesktopModel();state.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        state.selectMode("Spreadsheet");AndroidModeFlow desktop=new AndroidModeFlow(state);
        actual.put("A1","=2+3");desktop.sheet().put("A1","=2+3");
        android.key("TOOLS");desktop.press("TOOLS");
        check(android.skin.isMenuOpen()&&desktop.stage()==AndroidModeFlow.Stage.MENU,profile+" Spreadsheet TOOLS both menu");
        String[] original=(String[])field(android.skin,"menuItems");
        check(Arrays.equals(original,desktop.view().lines),profile+" Spreadsheet TOOLS menu identical");
        android.key("MENU_PICK:4");desktop.press("MENU_PICK:4");
        check("A1".equals(field(android.activity,"sheetPasteFrom")),"Android copy source A1");
        check(desktop.stage()==AndroidModeFlow.Stage.SHEET_PICK,"Desktop copy source A1 selection stage");
        android.key("DOWN");desktop.press("DOWN");android.key("EXE");desktop.press("EXE");
        check(actual.displayed("A2")==desktop.sheet().displayed("A2"),"Copy destination formula result identical");
        check("A3".equals(android.skin.selectedCell())&&desktop.view().title.contains("A3"),"Copy advances both cursors to A3");
        check(desktop.stage()==AndroidModeFlow.Stage.SHEET_PICK,"Desktop retains Copy standby as Android");
        android.key("BACK");desktop.press("BACK");
        check("".equals(field(android.activity,"sheetPasteFrom"))&&desktop.stage()==AndroidModeFlow.Stage.SHEET,"BACK cancels both paste modes");
        android.key("UP");desktop.press("UP");
        android.key("EXE");desktop.press("EXE");
        check(android.skin.isEntryOpen()&&desktop.stage()==AndroidModeFlow.Stage.FORM,"Both open cell editor in LCD");
        android.key("CATALOG");desktop.press("CATALOG");
        check(android.skin.isMenuOpen()&&desktop.stage()==AndroidModeFlow.Stage.MENU,"Both open contextual formula catalog");
        android.key("MENU_PICK:0");desktop.press("MENU_PICK:0");
        check(Arrays.equals((String[])field(android.skin,"menuItems"),desktop.view().lines),"Contextual Spreadsheet catalog children identical");
    }
    private static void solver(String profile)throws Exception {
        Android android=new Android(profile);android.key("APP:5");android.key("MENU_PICK:2");
        DesktopModel state=new DesktopModel();state.switchCalculatorProfile(CalculatorProfile.valueOf(profile));state.selectMode("Equation");
        AndroidModeFlow desktop=new AndroidModeFlow(state);desktop.press("MENU_PICK:2");
        check("SOLVER • Equation".equals(field(field(android.activity,"activeForm"),"title")),"Android Solver equation field");
        check(desktop.stage()==AndroidModeFlow.Stage.FORM,"Desktop Solver equation field");
        for(String key:new String[]{"x","x²","−","2","EXE"}){android.key(key);desktop.press(key);}
        check("Solve Target".equals(field(android.skin,"menuTitle")),"Android Solve Target menu");
        check(Arrays.equals((String[])field(android.skin,"menuItems"),desktop.view().lines),"Solver variable selection identical");
        android.key("MENU_PICK:0");desktop.press("MENU_PICK:0");
        check("SOLVER • Initial Value".equals(field(field(android.activity,"activeForm"),"title")),"Android initial guess field");
        check(desktop.stage()==AndroidModeFlow.Stage.FORM,"Desktop initial guess field");
        for(String key:new String[]{"1","EXE","EXE"}){android.key(key);desktop.press(key);}
        check(android.skin.isResultPagesOpen()&&desktop.stage()==AndroidModeFlow.Stage.RESULT,"Both render Solver results");
        EquationSolver.Result original=(EquationSolver.Result)field(android.activity,"cwSolverLast");
        check(original!=null&&original.converged,"Android solver converged");
        check(Math.abs(state.variable("x").re-original.root)<1e-10,"Same numerical root in Android and Windows");
        android.key("BACK");desktop.press("BACK");
        check(desktop.stage()==AndroidModeFlow.Stage.FORM,"Both BACK to initial guess screen");
    }
    public static void main(String[] args)throws Exception {
        for(String profile:new String[]{"CW","ENHANCED"}){spreadsheet(profile);solver(profile);}
        System.out.println("PASS: "+assertions+" direct Android MainActivity vs desktop v4.23 Spreadsheet/Solver workflow checks");
    }
}
