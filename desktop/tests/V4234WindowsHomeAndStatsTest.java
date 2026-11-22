package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.util.Arrays;

/** Runs under a plain Windows JDK: no Android stubs or graphics dependencies. */
public final class V4234WindowsHomeAndStatsTest {
    private static int checks;
    private static void check(boolean ok,String where){checks++;if(!ok)throw new AssertionError(where);}
    public static void main(String[] args){
        CwHomeNavigation g=new CwHomeNavigation(13);
        check(g.selected()==0 && g.page()==0,"Initial HOME icon");
        g.move("UP");check(g.selected()==12 && g.page()==2,"UP from first icon goes to last column icon");
        g.move("DOWN");check(g.selected()==0,"DOWN from final page returns top");
        g.move("RIGHT");check(g.selected()==1,"RIGHT moves one icon");
        g.move("DOWN");check(g.selected()==4,"DOWN moves one grid row");
        g.move("LEFT");check(g.selected()==3,"LEFT moves one icon");
        g.move("UP");check(g.selected()==0,"UP moves one grid row");
        g.choose(12);check(g.page()==2 && g.pageCount()==3,"Thirteen apps over three LCD pages");
        g.reset();check(g.selected()==0,"HOME always resets first app");
        for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            DesktopModel m=new DesktopModel();m.switchCalculatorProfile(profile);
            check(m.modes().length==13,profile+" thirteen apps");
            m.selectMode("Statistics");
            HardwareModeSession h=new HardwareModeSession(m,new DesktopModeService(m));
            check(h.screen()==HardwareModeSession.Screen.TYPE,profile+" Statistics type menu");
            h.press("2");check(h.screen()==HardwareModeSession.Screen.TYPE,profile+" digit does not select CW menu");
            h.press("DOWN");h.press("EXE");check(h.screen()==HardwareModeSession.Screen.STAT_GRID,profile+" paired Statistics");
            h.press("EXE");check(h.screen()==HardwareModeSession.Screen.STAT_OPTIONS,profile+" CW EXE results menu");
        }
        DesktopModel es=new DesktopModel();es.switchCalculatorProfile(CalculatorProfile.ES);
        es.selectMode("STAT");HardwareModeSession h=new HardwareModeSession(es,new DesktopModeService(es));
        check(h.screen()==HardwareModeSession.Screen.TYPE,"ES type selector");
        h.press("1");check(h.screen()==HardwareModeSession.Screen.STAT_GRID,"ES Statistics data editor");
        h.press("5");h.press("EXE");h.press("AC");
        check(h.screen()==HardwareModeSession.Screen.STAT_CALC,"ES AC goes directly to Statistics Calc");
        h.press("STAT_SHIFT1");check(h.screen()==HardwareModeSession.Screen.STAT_TOOLS,"ES SHIFT+1 Calc menu");
        check(Arrays.equals(h.view().lines,new String[]{"Type","Data","Sum","Var","Distr","MinMax"}),"ES Stats Calc six physical options");
        System.out.println("PASS: "+checks+" Windows-JDK CW HOME/ES Statistics physical controller checks");
    }
}
