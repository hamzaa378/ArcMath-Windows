import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

/** Tests real MainActivity key routes and the state changes behind CW menus. */
public final class V40ModeUiTest {
    static int assertions;
    static void ok(boolean yes,String msg){assertions++;if(!yes)throw new AssertionError(msg);}
    static void eq(Object expected,Object actual,String msg){
        ok(Objects.equals(expected,actual),msg+" expected="+expected+" actual="+actual);
    }
    static Field field(Class<?> cls,String name)throws Exception{
        Field f=cls.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Method method(Class<?> cls,String name,Class<?>... classes)throws Exception{
        Method m=cls.getDeclaredMethod(name,classes);m.setAccessible(true);return m;
    }
    static class Session {
        final MainActivity app=new MainActivity();final CalculatorSkin skin;
        Session(String... keys)throws Exception{
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)field(MainActivity.class,"skin").get(app);
            for(String key:keys)press(key);
        }
        void press(String key)throws Exception{
            try{method(MainActivity.class,"onKey",String.class).invoke(app,key);}
            catch(InvocationTargetException e){throw new AssertionError("onKey("+key+")",e.getCause());}
        }
        void pressAll(String... keys)throws Exception{for(String key:keys)press(key);}
        Object get(String name)throws Exception{return field(MainActivity.class,name).get(app);}
        void put(String name,Object value)throws Exception{field(MainActivity.class,name).set(app,value);}
        String title()throws Exception{return (String)field(CalculatorSkin.class,"menuTitle").get(skin);}
        void title(String title)throws Exception{eq(title,title(),"menu heading");}
        String[] entries()throws Exception{return (String[])field(CalculatorSkin.class,"menuItems").get(skin);}
        void finishGrid()throws Exception{method(MainActivity.class,"finishGrid").invoke(app);}
        CalculatorGrid grid()throws Exception{
            Object state=get("activeGrid");ok(state!=null,"grid active");
            return (CalculatorGrid)field(state.getClass(),"editor").get(state);
        }
        @SuppressWarnings("unchecked") Map<String,Complex> vars()throws Exception{return (Map<String,Complex>)get("vars");}
        @SuppressWarnings("unchecked") Map<String,double[][]> matrices()throws Exception{return (Map<String,double[][]>)get("matrices");}
        @SuppressWarnings("unchecked") Map<String,double[]> vectors()throws Exception{return (Map<String,double[]>)get("vectors");}
        @SuppressWarnings("unchecked") Map<String,String> parameters()throws Exception{return (Map<String,String>)get("distributionParametersMemory");}
    }
    static void seed(Session s)throws Exception{
        s.vars().put("a",Complex.real(23));s.vars().put("ans",Complex.real(31));
        s.put("last",Complex.real(31));
        s.matrices().put("MatA",new double[][]{{1,2},{3,4}});
        s.vectors().put("VctB",new double[]{1,2,3});
        s.parameters().put("μ","12");
        s.put("fFunction","x^2+1");s.put("gFunction","x+5");
        s.put("displayContrast",8);s.put("autoPowerOffMinutes",60);
    }
    static void reset(Session s,int kind)throws Exception{
        s.pressAll("SETTINGS","MENU_PICK:2","MENU_PICK:"+kind,"MENU_PICK:1");
    }
    public static void main(String[] args)throws Exception{
        // Real CW Matrix opens calculation screen; VARIABLE enters register list.
        Session matrix=new Session("PROFILE:CW","APP:9");
        ok(!matrix.skin.isMenuOpen(),"CW Matrix starts at calculation screen");
        matrix.press("VARIABLE");matrix.title("MATRIX • VARIABLES");
        matrix.press("MENU_PICK:0");matrix.title("MatA • MATRIX SIZE?");
        eq("Rows  2",matrix.entries()[0],"default matrix row count");
        eq("Columns  2",matrix.entries()[1],"default matrix column count");
        matrix.pressAll("MENU_PICK:0","MENU_PICK:2");
        matrix.title("MatA • MATRIX SIZE?");eq("Rows  3",matrix.entries()[0],"Rows menu updates dimension");
        matrix.pressAll("MENU_PICK:1","MENU_PICK:0");
        matrix.title("MatA • MATRIX SIZE?");eq("Columns  1",matrix.entries()[1],"Columns menu updates dimension");
        matrix.press("MENU_PICK:2");
        eq(3,matrix.grid().rows,"Confirm creates 3-row editor");
        eq(1,matrix.grid().columns,"Confirm creates 1-column editor");
        matrix.grid().load(new double[][]{{2},{3},{4}});matrix.finishGrid();
        eq(3,matrix.matrices().get("MatA").length,"saved MatA retains selected dimensions");
        matrix.press("HOME");ok(matrix.matrices().containsKey("MatA"),"MatA survives HOME");
        // Distribution physical order and optional List branches.
        Session dist=new Session("PROFILE:CW","APP:2");dist.title("DISTRIBUTION");
        eq("Binomial PD",dist.entries()[0],"first original distribution type");
        eq("Normal PD",dist.entries()[2],"Normal PD physical position");
        dist.press("MENU_PICK:0");dist.title("Binomial PD");
        dist.press("MENU_PICK:0");ok(dist.skin.isDistributionOpen(),"Binomial has List editor");
        Session normal=new Session("PROFILE:CW","APP:2","MENU_PICK:2");
        ok(normal.get("activeForm")!=null,"Normal PD enters Variable form directly");
        // Settings & Data clears application stores but preserves normal memory and Ans.
        Session settings=new Session("PROFILE:CW","APP:0");seed(settings);reset(settings,0);
        ok(settings.matrices().isEmpty(),"Settings & Data clears matrices");
        ok(settings.vectors().isEmpty(),"Settings & Data clears vectors");
        ok(settings.parameters().isEmpty(),"Settings & Data clears distribution parameters");
        eq("",settings.get("fFunction"),"Settings & Data clears f(x)");
        eq("",settings.get("gFunction"),"Settings & Data clears g(x)");
        eq(23d,settings.vars().get("a").re,"Settings & Data preserves A");
        eq(31d,settings.vars().get("ans").re,"Settings & Data preserves Ans");
        eq(8,settings.get("displayContrast"),"Settings & Data preserves contrast");
        eq(60,settings.get("autoPowerOffMinutes"),"Settings & Data preserves Auto Power Off");
        // Variable Memory clears Ans and A but does not remove MatA, VctB or f/g.
        Session variables=new Session("PROFILE:CW","APP:0");seed(variables);reset(variables,1);
        ok(variables.matrices().containsKey("MatA"),"Variable Memory preserves matrix");
        ok(variables.vectors().containsKey("VctB"),"Variable Memory preserves vector");
        eq("x^2+1",variables.get("fFunction"),"Variable Memory preserves f(x)");
        eq(0d,variables.vars().get("a").re,"Variable Memory zeros A");
        eq(0d,variables.vars().get("ans").re,"Variable Memory zeros Ans");
        // Initialize All clears both categories and keeps contrast/power-off.
        Session all=new Session("PROFILE:CW","APP:0");seed(all);reset(all,2);
        ok(all.matrices().isEmpty(),"Initialize All clears MatA");
        ok(all.vectors().isEmpty(),"Initialize All clears VctB");
        eq(0d,all.vars().get("a").re,"Initialize All zeros variables");
        eq(0d,all.vars().get("ans").re,"Initialize All clears Ans");
        eq(8,all.get("displayContrast"),"Initialize All preserves contrast");
        eq(60,all.get("autoPowerOffMinutes"),"Initialize All preserves Auto Power Off");
        // Original CW HOME preserves f/g definitions and named matrix/vector stores.
        Session home=new Session("PROFILE:CW","APP:0");seed(home);home.press("HOME");
        eq("x^2+1",home.get("fFunction"),"HOME preserves defining f(x)");
        eq("x+5",home.get("gFunction"),"HOME preserves defining g(x)");
        ok(home.matrices().containsKey("MatA"),"HOME preserves MatA");
        ok(home.vectors().containsKey("VctB"),"HOME preserves VctB");
        // MatAns is a real calculation result: + starts MatAns+, while
        // HOME alone preserves it and another app clears it.
        Session matrixAnswer=new Session("PROFILE:CW","APP:9");
        matrixAnswer.matrices().put("MatA",new double[][]{{1,2},{3,4}});
        matrixAnswer.matrices().put("MatB",new double[][]{{2,0},{0,2}});
        StringBuilder expression=(StringBuilder)matrixAnswer.get("expr");
        expression.append("MatA+MatB");matrixAnswer.put("cursor",expression.length());
        matrixAnswer.press("EXE");
        ok(matrixAnswer.skin.isResultPagesOpen(),"Matrix calculation displays MatAns screen");
        ok(matrixAnswer.matrices().containsKey("MatAns"),"MatAns stored");
        matrixAnswer.press("+");
        eq("MatAns+",expression.toString(),"operator seeds a new calculation from MatAns");
        matrixAnswer.press("AC");matrixAnswer.press("HOME");
        ok(matrixAnswer.matrices().containsKey("MatAns"),"MatAns retained on HOME");
        matrixAnswer.press("APP:9");
        ok(matrixAnswer.matrices().containsKey("MatAns"),"MatAns retained on same-app reentry");
        matrixAnswer.pressAll("HOME","APP:10");
        ok(!matrixAnswer.matrices().containsKey("MatAns"),"MatAns cleared on switching to different app");
        // The equivalent VctAns result key routes are independent of matrix state.
        Session vectorAnswer=new Session("PROFILE:CW","APP:10");
        vectorAnswer.vectors().put("VctA",new double[]{1,2});
        vectorAnswer.vectors().put("VctB",new double[]{3,4});
        StringBuilder ve=(StringBuilder)vectorAnswer.get("expr");
        ve.append("VctA+VctB");vectorAnswer.put("cursor",ve.length());
        vectorAnswer.press("EXE");
        ok(vectorAnswer.skin.isResultPagesOpen(),"Vector calculation displays VctAns screen");
        vectorAnswer.press("−");
        eq("VctAns−",ve.toString(),"operator seeds calculation from VctAns");
        vectorAnswer.press("AC");vectorAnswer.press("HOME");
        ok(vectorAnswer.vectors().containsKey("VctAns"),"VctAns survives HOME");
        vectorAnswer.press("APP:9");
        ok(!vectorAnswer.vectors().containsKey("VctAns"),"VctAns cleared on app change");
        System.out.println("PASS: "+assertions+" v4.0 production MainActivity UI/state assertions");
    }
}
