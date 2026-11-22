package com.novacalc.desktop;

import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.Complex;
import java.lang.reflect.*;
import java.util.Arrays;
import java.util.Map;

/** Compare physical Statistics CATALOG with Android's production dispatcher. */
public final class V4243AndroidStatisticsDifferentialTest {
    private static int checks;
    private static void check(boolean ok,String desc){checks++;if(!ok)throw new AssertionError(desc);}
    private static Object field(Object o,String name)throws Exception {
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static class Android {
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Android(String profile)throws Exception {
            Method init=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            init.setAccessible(true);init.invoke(app,new Object[]{null});
            skin=(CalculatorSkin)field(app,"skin");press("PROFILE:"+profile);press("APP:1");
        }
        void press(String k)throws Exception {
            Method onKey=MainActivity.class.getDeclaredMethod("onKey",String.class);onKey.setAccessible(true);
            try{onKey.invoke(app,k);}catch(InvocationTargetException e){throw new AssertionError("Android "+k,e.getCause());}
        }
    }
    @SuppressWarnings("unchecked")
    private static void compare(String profile)throws Exception {
        Android a=new Android(profile);
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        m.selectMode("Statistics");HardwareModeSession d=new HardwareModeSession(m,new DesktopModeService(m));
        for(String key:new String[]{"EXE","7","EXE","UP","CATALOG"}){a.press(key);d.press(key);}
        check(a.skin.isMenuOpen(),"Android Statistics CATALOG is a menu");
        check(a.skin.isStatisticsOpen(),"Android Statistics underlying table retained");
        check(d.screen()==HardwareModeSession.Screen.STAT_STORE_VARIABLES,"Desktop Store menu");
        check(field(a.skin,"menuTitle").equals(d.view().title),"Catalog title parity");
        check(Arrays.equals((String[])field(a.skin,"menuItems"),d.view().lines),"Catalog entry parity");
        check(a.skin.selectedMenuItem()==d.selection(),"Catalog selection parity");
        for(String key:new String[]{"3","DOWN","RIGHT"}){
            a.press(key);d.press(key);
        }
        check(a.skin.isMenuOpen(),"Android B= Store submenu");
        check(d.screen()==HardwareModeSession.Screen.STAT_STORE_ACTION,"Desktop B= Store submenu");
        check(field(a.skin,"menuTitle").equals(d.view().title),"Store child title parity");
        check(Arrays.equals((String[])field(a.skin,"menuItems"),d.view().lines),"Store child entries parity");
        a.press("EXE");d.press("EXE");
        Map<String,Complex> vars=(Map<String,Complex>)field(a.app,"vars");
        check(Math.abs(vars.get("b").re-7.0)<1e-9,"Android STO selected cell");
        check(Math.abs(m.variable("B").re-vars.get("b").re)<1e-9,"Desktop stored same value");
        check(d.screen()==HardwareModeSession.Screen.STAT_GRID,"Desktop returns to editor after Store");
        a.press("CATALOG");d.press("CATALOG");
        a.press("AC");d.press("AC");
        check(!a.skin.isMenuOpen()&&d.screen()==HardwareModeSession.Screen.STAT_GRID,"AC closes catalog to editor");
    }
    public static void main(String[] args)throws Exception {
        compare("CW");compare("ENHANCED");
        System.out.println("PASS: "+checks+" direct Android Statistics CATALOG differential assertions");
    }
}
