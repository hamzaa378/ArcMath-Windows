package com.novacalc.desktop;

import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import java.lang.reflect.*;
import java.util.Arrays;

/** The production Android MainActivity form is the oracle for graph entry. */
public final class V4232AndroidGraphDifferentialTest {
    private static int n;
    private static void check(boolean b,String message){n++;if(!b)throw new AssertionError(message);}
    private static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static void set(Object o,String name,Object value)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value);
    }
    private static void call(MainActivity a,String name)throws Exception{
        Method method=MainActivity.class.getDeclaredMethod(name);method.setAccessible(true);method.invoke(a);
    }
    private static void key(MainActivity a,String key)throws Exception{
        Method method=MainActivity.class.getDeclaredMethod("onKey",String.class);method.setAccessible(true);
        method.invoke(a,key);
    }
    public static void main(String[] args)throws Exception {
        MainActivity android=new MainActivity();
        Method create=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
        create.setAccessible(true);create.invoke(android,new Object[]{null});
        key(android,"PROFILE:ENHANCED");
        set(android,"fFunction","x^2");
        call(android,"plotFunction");
        Object form=field(android,"activeForm");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);m.tableF="x^2";
        EnhancedGraphWorkflow windows=new EnhancedGraphWorkflow(m);
        check("ADVANCED • FUNCTION PLOT".equals(field(form,"title")),"Same graph form title");
        check(Arrays.equals((String[])field(form,"prompts"),new String[]{"f(x) expression","Minimum x","Maximum x"}),"Same prompts");
        String[] defaults=(String[])field(form,"values");
        check(defaults[0].equals(windows.value(0))&&defaults[1].equals(windows.value(1))&&defaults[2].equals(windows.value(2)),"Same initial graph parameters");
        for(String action:new String[]{"EXE","AC","1","EXE","AC","3","EXE"}){
            key(android,action);windows.press(action);
        }
        CalculatorSkin skin=(CalculatorSkin)field(android,"skin");
        check(skin.isPlotOpen()&&windows.isReady(),"Same key sequence opens graph on Android and Windows");
        double[] androidX=(double[])field(skin,"graphX");
        check(androidX.length==windows.graph().x.length,"Same sample count");
        for(int i=0;i<androidX.length;i++){
            if(Double.doubleToLongBits(androidX[i])!=Double.doubleToLongBits(windows.graph().x[i]))
                throw new AssertionError("Sample X mismatch at "+i);
        }
        check(windows.graph().minX==1&&windows.graph().maxX==3,"Both render customized X range");
        check("x^2".equals(m.tableF),"Graph leaves stored Table function intact");
        System.out.println("PASS: "+n+" Android MainActivity versus Windows graph form and numeric range comparisons");
    }
}
