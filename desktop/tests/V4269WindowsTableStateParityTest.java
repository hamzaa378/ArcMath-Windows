package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;

/** Runs on Windows JDK 17 without Android UI stubs. The companion
 * V4269TableProfileAndStatisticsParityTest executes real MainActivity. */
public final class V4269WindowsTableStateParityTest {
    private static int checks;
    private static void ok(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    private static HardwareModeSession start(DesktopModel m,String name){
        m.selectMode(name);return new HardwareModeSession(m,new DesktopModeService(m));
    }
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
        HardwareModeSession table=start(m,"Table");
        ok(table.view().grid!=null&&m.storedNumberTable.rows()==4,"Android initial four x rows");
        table.press("2");
        ok(table.screen()==HardwareModeSession.Screen.ANDROID_TABLE&&table.view().grid!=null&&table.view().grid.selectedValue.contains("2"),"Input retains Table grid and visible draft");
        table.press("EXE");
        ok("2".equals(m.storedNumberTable.value(0,0)),"x value committed");
        ok(m.storedNumberTable.row()==1,"Commit advances to next x row");
        table.press("+");
        ok("3".equals(m.storedNumberTable.value(1,0)),"Table row stepping uses configured interval");
        table.touchTableCell(1,0);table.press("AC");table.press("1");table.press("÷");table.press("0");table.press("EXE");
        ok(table.androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR&&table.view().lines[0].equals("Math ERROR"),"Invalid numeric input opens original recoverable Math ERROR");
        ok("3".equals(m.storedNumberTable.value(1,0)),"Invalid x does not corrupt saved row");
        table.press("BACK");table.press("AC");ok(table.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"Back and AC recover same Table");
        table.touchTableHeader(1);table.press("AC");table.press("x");table.press("^");table.press("2");table.press("EXE");
        ok("x^2".equals(m.tableF),"Function editor saves validated f(x)");
        ok("4".equals(m.storedNumberTable.value(0,1)),"Table f(x) cells updated");
        table.press("BACK");table.press("AC");
        m.switchCalculatorProfile(CalculatorProfile.ES);m.switchCalculatorProfile(CalculatorProfile.CW);
        ok(m.tableF.isEmpty()&&m.tableG.isEmpty(),"AC clear persists through profile change");
        m.defineFunction(true,"x+5");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);m.defineFunction(true,"x^3");
        m.switchCalculatorProfile(CalculatorProfile.DJ_120D);
        ok(m.tableF.isEmpty(),"DJ mode cannot expose advanced function cache");
        m.switchCalculatorProfile(CalculatorProfile.MJ_12D);
        ok(m.tableF.isEmpty(),"MJ mode cannot expose advanced function cache");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        ok("x^3".equals(m.tableF),"Advanced definition restored after commercial modes");
        m.switchCalculatorProfile(CalculatorProfile.CW);
        ok("x+5".equals(m.tableF),"CW functions do not leak from Advanced");
        HardwareModeSession stat=start(m,"Statistics");stat.press("EXE");stat.press("2");stat.press("EXE");
        stat.press("TOOLS");stat.press("MENU_PICK:1");stat.press("MENU_PICK:0");
        ok(m.statFrequencyDefault(),"Statistics frequency preference updated");
        ok(stat.statisticsTable().frequency,"Statistics frequency editor enabled");
        ok(stat.statisticsTable().value(0,0)==null,"Changing frequency clears observations");
        HardwareModeSession next=start(m,"Statistics");next.press("EXE");
        ok(next.statisticsTable().frequency,"Statistics frequency persists across session");
        System.out.println("PASS: "+checks+" Windows-hosted Table/state/Statistics Android-derived assertions");
    }
}
