package com.novacalc.desktop;

import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import java.lang.reflect.*;
import java.util.Arrays;

/** Compare literal physical key sequences against Android's real MainActivity.
 * The CW digit test uses the physical key (not MENU_PICK shortcuts).
 * Android is compiled against stubs: visual/platform parity is NOT inferred.
 */
public final class V4233SubmenuDifferentialTest {
    private static int checks;
    private static void check(boolean x,String where){checks++;if(!x)throw new AssertionError(where);}
    private static Object field(Object source,String name)throws Exception{
        Field f=source.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(source);
    }
    private static final class Android {
        final MainActivity activity=new MainActivity();
        final CalculatorSkin skin;
        Android(String profile)throws Exception{
            Method create=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            create.setAccessible(true);create.invoke(activity,new Object[]{null});
            skin=(CalculatorSkin)field(activity,"skin");key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:0");
        }
        void key(String code)throws Exception {
            Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);
            try{m.invoke(activity,code);}catch(InvocationTargetException e){
                throw new AssertionError("Android key failed: "+code,e.getCause());
            }
        }
        String title()throws Exception{return (String)field(skin,"menuTitle");}
        String[] entries()throws Exception{return (String[])field(skin,"menuItems");}
    }
    private static void settings(String profile)throws Exception{
        Android a=new Android(profile);
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        DeviceMenuController d=new DeviceMenuController(m,s->{});
        a.key("SETTINGS");d.settings();
        sameMenu(a,d,profile+" settings");
        a.key("2");d.press("2");sameMenu(a,d,profile+" ignores CW menu digit");
        check(d.view().selected==0&&a.skin.selectedMenuItem()==0,"CW digit does not choose a setting");
        for(int n=0;n<3;n++){a.key("DOWN");d.press("DOWN");}
        a.key("RIGHT");d.press("RIGHT");sameMenu(a,d,"Get Started RIGHT does not enter a submenu");
        for(int n=0;n<3;n++){a.key("UP");d.press("UP");}
        a.key("RIGHT");d.press("RIGHT");sameMenu(a,d,"RIGHT opens Calc Settings");
        a.key("DOWN");d.press("DOWN");a.key("RIGHT");d.press("RIGHT");sameMenu(a,d,"RIGHT opens Angle Unit");
        a.key("LEFT");d.press("LEFT");sameMenu(a,d,"LEFT goes to Calc Settings");
        a.key("LEFT");d.press("LEFT");sameMenu(a,d,"LEFT goes to Settings");
        a.key("AC");d.press("AC");check(!a.skin.isMenuOpen()&&!d.isOpen(),"AC closes full menu stack");
    }
    private static void sameMenu(Android a,DeviceMenuController d,String detail)throws Exception{
        DeviceMenuController.View v=d.view();
        check(a.skin.isMenuOpen()&&v!=null,detail+" both menus open");
        check(Arrays.equals(a.entries(),v.entries),detail+" Android "+Arrays.toString(a.entries())+
            " desktop "+Arrays.toString(v.entries));
        check(a.skin.selectedMenuItem()==v.selected,detail+" selected index Android="+
            a.skin.selectedMenuItem()+" desktop="+v.selected);
    }
    private static void sameFlow(Android a,AndroidModeFlow d,String detail)throws Exception{
        check(a.skin.isMenuOpen()&&d.stage()==AndroidModeFlow.Stage.MENU,detail+" both are in menu");
        check(Arrays.equals(a.entries(),d.view().lines),detail+" entries Android="+
            Arrays.toString(a.entries())+" desktop="+Arrays.toString(d.view().lines));
        check(a.skin.selectedMenuItem()==d.view().selected,detail+" cursor parity");
    }
    private static void equation(String profile)throws Exception{
        Android a=new Android(profile);a.key("APP:5");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Equation");AndroidModeFlow d=new AndroidModeFlow(m);
        sameFlow(a,d,profile+" equation root");
        a.key("2");d.press("2");sameFlow(a,d,"CW Equation ignores physical digit 2");
        a.key("RIGHT");d.press("RIGHT");sameFlow(a,d,"CW Equation RIGHT opens simultaneous-equation choices");
        a.key("LEFT");d.press("LEFT");sameFlow(a,d,"CW Equation LEFT returns to parent");
        a.key("DOWN");d.press("DOWN");sameFlow(a,d,"CW Equation DOWN highlights polynomial");
        a.key("RIGHT");d.press("RIGHT");sameFlow(a,d,"CW Equation RIGHT opens polynomial choices");
        a.key("AC");d.press("AC");
        check(!a.skin.isMenuOpen()&&d.stage()!=AndroidModeFlow.Stage.MENU,"CW Equation AC closes menu");
    }
    private static void table(String profile)throws Exception{
        Android a=new Android(profile);a.key("APP:4");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Table");AndroidModeFlow d=new AndroidModeFlow(m);
        a.key("TOOLS");d.press("TOOLS");sameFlow(a,d,"CW Table TOOLS");
        a.key("RIGHT");d.press("RIGHT");sameFlow(a,d,"CW Table Range is not a RIGHT submenu");
        a.key("DOWN");d.press("DOWN");a.key("RIGHT");d.press("RIGHT");
        sameFlow(a,d,"CW Table Define f/g RIGHT submenu");
        a.key("LEFT");d.press("LEFT");sameFlow(a,d,"CW Table LEFT returns to TOOLS");
    }
    private static void statistics(String profile)throws Exception{
        Android a=new Android(profile);a.key("APP:1");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Statistics");HardwareModeSession d=new HardwareModeSession(m,new DesktopModeService(m));
        check(Arrays.equals(a.entries(),d.view().lines),"CW Stat type menu matches");
        a.key("2");d.press("2");check(d.screen()==HardwareModeSession.Screen.TYPE,"CW Stat ignores numeric menu 2");
        a.key("DOWN");d.press("DOWN");a.key("EXE");d.press("EXE");
        check(a.skin.isStatisticsOpen()&&d.screen()==HardwareModeSession.Screen.STAT_GRID,"CW paired stat editor");
        a.key("EXE");d.press("EXE");
        check(Arrays.equals(a.entries(),d.view().lines),"CW paired stat results/options menu");
        a.key("DOWN");d.press("DOWN");a.key("DOWN");d.press("DOWN");
        a.key("EXE");d.press("EXE");
        check(a.skin.isMenuOpen()&&d.screen()==HardwareModeSession.Screen.STAT_REGRESSIONS,"Regression type submenu required");
        check(Arrays.equals(a.entries(),d.view().lines),"CW paired Statistics Calc regression choices equal Android");
    }
    private static void statisticsRegressionResults(String profile)throws Exception{
        Android a=new Android(profile);a.key("APP:1");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Statistics");HardwareModeSession d=new HardwareModeSession(m,new DesktopModeService(m));
        a.key("DOWN");d.press("DOWN");a.key("EXE");d.press("EXE");
        a.key("EXE");d.press("EXE");a.key("DOWN");d.press("DOWN");
        a.key("EXE");d.press("EXE");
        check(a.skin.isMenuOpen()&&d.screen()==HardwareModeSession.Screen.STAT_REGRESSIONS,
            "CW regression-results submenu present");
        check(Arrays.equals(a.entries(),d.view().lines),"CW Regression Results labels equal Android");
    }
    private static void baseCatalog(String profile)throws Exception{
        Android a=new Android(profile);a.key("APP:8");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Base-N");AndroidModeFlow d=new AndroidModeFlow(m);
        a.key("CATALOG");d.press("CATALOG");sameFlow(a,d,"CW Base-N CATALOG root");
        a.key("RIGHT");d.press("RIGHT");sameFlow(a,d,"CW Base-N Hex Value child");
        a.key("LEFT");d.press("LEFT");sameFlow(a,d,"CW Base-N return to CATALOG");
        a.key("DOWN");d.press("DOWN");a.key("RIGHT");d.press("RIGHT");
        sameFlow(a,d,"CW Base-N Base Prefix child");
    }
    private static void spreadsheetTools(String profile)throws Exception{
        Android a=new Android(profile);a.key("APP:3");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Spreadsheet");AndroidModeFlow d=new AndroidModeFlow(m);
        a.key("TOOLS");d.press("TOOLS");sameFlow(a,d,"Spreadsheet TOOLS root");
        a.key("RIGHT");d.press("RIGHT");sameFlow(a,d,"Spreadsheet TOOLS RIGHT ignored for nonchildren");
        for(int i=0;i<8;i++){a.key("DOWN");d.press("DOWN");}
        a.key("EXE");d.press("EXE");sameFlow(a,d,"Spreadsheet Show Cell submenu");
    }
    private static void esStatistics()throws Exception{
        Android a=new Android("ES");a.key("MODE");a.key("3");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ES);
        m.selectMode("STAT");HardwareModeSession d=new HardwareModeSession(m,new DesktopModeService(m));
        check(Arrays.equals(a.entries(),d.view().lines),"ES type submenu");
        a.key("1");d.press("1");
        a.key("SHIFT");a.key("1");d.press("STAT_SHIFT1");
        check(Arrays.equals(a.entries(),d.view().lines),"ES SHIFT+1 editor categories exact");
        a.key("3");d.press("3");
        check(Arrays.equals(a.entries(),d.view().lines),"ES STAT Edit Ins / Del-A exact");
    }
    public static void main(String[] args)throws Exception{
        for(String profile:new String[]{"CW","ENHANCED"}){
            settings(profile);equation(profile);table(profile);statistics(profile);
            statisticsRegressionResults(profile);baseCatalog(profile);spreadsheetTools(profile);
        }
        esStatistics();
        System.out.println("PASS: "+checks+" v4.23.3 Android MainActivity vs desktop submenu/key-sequence checks");
    }
}
