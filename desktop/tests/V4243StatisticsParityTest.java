package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.util.Arrays;

/** Runs with JDK 17 alone, exercises real physical LCD key commands. */
public final class V4243StatisticsParityTest {
    private static int checks;
    private static void check(boolean ok,String what){checks++;if(!ok)throw new AssertionError(what);}
    private static HardwareModeSession stat(CalculatorProfile profile,boolean paired){
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(profile);
        model.selectMode("Statistics");
        HardwareModeSession session=new HardwareModeSession(model,new DesktopModeService(model));
        if(paired)session.press("DOWN");
        session.press("EXE");
        check(session.screen()==HardwareModeSession.Screen.STAT_GRID,"STAT editor");
        return session;
    }
    private static void cwStore(CalculatorProfile profile){
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(profile);model.selectMode("Statistics");
        HardwareModeSession stat=new HardwareModeSession(model,new DesktopModeService(model));
        stat.press("EXE");stat.press("7");stat.press("EXE");stat.press("UP");
        stat.press("CATALOG");
        check(stat.screen()==HardwareModeSession.Screen.STAT_STORE_VARIABLES,"CATALOG from STAT grid uses Store");
        check(stat.view().title.equals("STATISTICS • CATALOG"),"CW CATALOG header");
        check(Arrays.equals(stat.view().lines,new String[]{"A=","B=","C=","D=","E=","F=","x=","y=","z="}),"CW variable catalog");
        stat.press("3");check(stat.selection()==0,"numeric key must not select a CW menu item");
        stat.press("RIGHT");check(stat.screen()==HardwareModeSession.Screen.STAT_STORE_ACTION,"RIGHT enters variable sub-menu");
        check(stat.view().title.equals("A=")&&Arrays.equals(stat.view().lines,new String[]{"Store"}),"Store child matches Android");
        stat.press("LEFT");check(stat.screen()==HardwareModeSession.Screen.STAT_STORE_VARIABLES,"LEFT returns to variables");
        stat.press("EXE");stat.press("EXE");
        check(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"Store returns to STAT grid");
        check(Math.abs(model.variable("A").re-7.0)<1e-12,"Store uses selected observation, not Ans");
        check(model.input().isEmpty(),"Store does not add text to Calculate input");
        stat.press("CATALOG");stat.press("DOWN");stat.press("EXE");stat.press("EXE");
        check(Math.abs(model.variable("B").re-7.0)<1e-12,"Alternative variable stores current cell");
        stat.press("CATALOG");stat.press("AC");
        check(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"AC closes CW CATALOG");
        stat.press("BACK");check(stat.screen()==HardwareModeSession.Screen.STAT_OPTIONS,"BACK from CW STAT grid opens options");
    }
    private static void results(CalculatorProfile profile){
        HardwareModeSession session=stat(profile,false);
        session.press("3");session.press("EXE");session.press("UP");
        session.press("EXE");check(session.screen()==HardwareModeSession.Screen.STAT_OPTIONS,"EXE shows result choices");
        session.press("EXE");check(session.screen()==HardwareModeSession.Screen.STAT_RESULTS,"Result page");
        check(session.view().lines.length>=10,"CW stats should include multiple summary metrics");
        session.press("RIGHT");check(session.view().selected==5,"RIGHT jumps five result rows");
        session.press("LEFT");check(session.view().selected==0,"LEFT goes back five rows");
        session.press("EXE");check(session.screen()==HardwareModeSession.Screen.STAT_RESULTS,"EXE must not close Android STAT result page");
        session.press("BACK");check(session.screen()==HardwareModeSession.Screen.STAT_GRID,"BACK returns to data table");
    }
    private static void esCatalog(){
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.ES);
        model.selectMode("STAT");HardwareModeSession session=new HardwareModeSession(model,new DesktopModeService(model));
        session.press("1");session.press("CATALOG");
        check(session.screen()==HardwareModeSession.Screen.STAT_TOOLS,"ES CATALOG on STAT editor goes to tools, not CW Store");
        check(Arrays.equals(session.view().lines,new String[]{"Type","Data","Edit","Sum","Var","MinMax","Distr"}),"ES original menu inventory");
    }
    public static void main(String[] args){
        for(CalculatorProfile p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ENHANCED}){cwStore(p);results(p);}
        esCatalog();System.out.println("PASS: "+checks+" v4.24.3 JDK Statistics CATALOG and navigation parity assertions");
    }
}
