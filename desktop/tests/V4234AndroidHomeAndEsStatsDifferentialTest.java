package com.novacalc.desktop;

import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

/** Replays Android production dispatcher/skin, not a desktop-generated HOME fixture. */
public final class V4234AndroidHomeAndEsStatsDifferentialTest {
    private static int checks;
    private static void check(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
    private static Object field(Object obj,String name)throws Exception {
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);
    }
    private static final class Android {
        final MainActivity activity=new MainActivity();
        final CalculatorSkin skin;
        Android(String profile)throws Exception {
            Method init=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            init.setAccessible(true);init.invoke(activity,new Object[]{null});
            skin=(CalculatorSkin)field(activity,"skin");key("PROFILE:"+profile);
        }
        void key(String action)throws Exception {
            Method method=MainActivity.class.getDeclaredMethod("onKey",String.class);
            method.setAccessible(true);method.invoke(activity,action);
        }
    }
    private static void cwHome(String profile)throws Exception {
        Android a=new Android(profile);
        a.key("HOME");check(a.skin.isHomeOpen(),profile+" Android HOME displayed");
        CwHomeNavigation cursor=new CwHomeNavigation(13);
        String[] keys={"UP","DOWN","RIGHT","RIGHT","DOWN","DOWN","UP","LEFT","LEFT","LEFT","DOWN","DOWN","UP","RIGHT","UP","UP","RIGHT","DOWN","DOWN","LEFT","UP","UP","UP"};
        for(String key:keys){a.key(key);cursor.move(key);
            check(a.skin.selectedHome()==cursor.selected(),profile+" "+key+" expected "+a.skin.selectedHome()+" got "+cursor.selected());
            check(cursor.page()==a.skin.selectedHome()/6,profile+" HOME page after "+key);
        }
        a.key("HOME");cursor.reset();
        check(a.skin.selectedHome()==cursor.selected(),profile+" HOME resets selection to app 1");
        a.key("SETTINGS");check(a.skin.isInfoOpen(),profile+" Android HOME Settings opens Get Started info");
        a.key("BACK");check(!a.skin.isInfoOpen(),profile+" Android BACK closes Get Started info");
        a.key("HOME");cursor.reset();
        a.key("DOWN");cursor.move("DOWN");
        a.key("EXE");check(!a.skin.isHomeOpen(),profile+" HOME EXE launches app");
        check("SPREADSHEET".equals(field(a.activity,"mode")),profile+" HOME selected Spreadsheet");
        // Cross-model UI selection relies on DesktopModel's canonical thirteen app order.
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        model.quickSwitch(model.modes()[cursor.selected()]);
        check("Spreadsheet".equals(model.mode()),profile+" desktop app index 3");
    }
    private static void esStatistics()throws Exception {
        Android a=new Android("ES");
        a.key("MODE");a.key("3");
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.ES);
        model.selectMode("STAT");
        HardwareModeSession desktop=new HardwareModeSession(model,new DesktopModeService(model));
        check(Arrays.equals((String[])field(a.skin,"menuItems"),desktop.view().lines),"ES Stats type labels");
        a.key("1");desktop.press("1");
        check(a.skin.isStatisticsOpen()&&desktop.screen()==HardwareModeSession.Screen.STAT_GRID,"ES Stats editor");
        a.key("2");desktop.press("2");a.key("EXE");desktop.press("EXE");
        a.key("AC");desktop.press("AC");
        check((Boolean)field(a.activity,"statCalcActive"),"Android ES AC enters STAT Calc");
        check(desktop.screen()==HardwareModeSession.Screen.STAT_CALC,"Desktop ES AC enters STAT Calc");
        a.key("SHIFT");a.key("1");desktop.press("STAT_SHIFT1");
        check(Arrays.equals((String[])field(a.skin,"menuItems"),desktop.view().lines),"ES Calc SHIFT+1 six categories");
        a.key("4");desktop.press("4");a.key("2");desktop.press("2");
        check(desktop.screen()==HardwareModeSession.Screen.STAT_CALC,"ES Var mean returns to LCD expression");
        check(((StringBuilder)field(a.activity,"expr")).toString().equals("meanX"),"Android ES inserts meanX AST token");
        check(desktop.view().lines[0].contains("meanX"),"Desktop ES inserts same meanX AST token");
        // Re-enter a fresh STAT editor to check editor categories (7, not 6).
        Android b=new Android("ES");b.key("MODE");b.key("3");b.key("1");
        DesktopModel model2=new DesktopModel();model2.selectMode("STAT");
        HardwareModeSession d2=new HardwareModeSession(model2,new DesktopModeService(model2));d2.press("1");
        b.key("SHIFT");b.key("1");d2.press("STAT_SHIFT1");
        check(Arrays.equals((String[])field(b.skin,"menuItems"),d2.view().lines),"ES Editor SHIFT+1 seven categories");
        b.key("3");d2.press("3");
        check(Arrays.equals((String[])field(b.skin,"menuItems"),d2.view().lines),"ES editor Edit submenu Ins Del-A");
    }
    public static void main(String[] args)throws Exception {
        cwHome("CW");
        Android advanced=new Android("ENHANCED");
        check(advanced.skin.isAdvancedStudioHomeOpen(),"Android v4.21.27 Advanced opens Studio dashboard");
        check(!advanced.skin.isHomeOpen(),"Advanced Studio is not physical CW HOME");
        advanced.key("ADVANCED_STUDIO");
        check(advanced.skin.isAdvancedStudioHomeOpen(),"Advanced Studio reopens independently");
        esStatistics();
        System.out.println("PASS: "+checks+" Android CW HOME/Enhanced HOME and ES Statistics differential checks");
    }
}
