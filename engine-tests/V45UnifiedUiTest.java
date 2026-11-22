import com.novacalc.app.MainActivity;
import com.novacalc.app.math.Complex;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;

/** Regression of the real ES/CW calculator key dispatcher after parser removal.
 * Source JVM tests, not screen captures or Android instrumentation. */
public final class V45UnifiedUiTest {
    static int checks;
    static Field field(Class<?> c,String n)throws Exception{Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}
    static Method method(Class<?> c,String n,Class<?>...args)throws Exception{Method m=c.getDeclaredMethod(n,args);m.setAccessible(true);return m;}
    static final Method KEY;
    static final Field ERROR,ANS,EXPR,NATURAL,MODE,SKIN;
    static{
        try{
            KEY=method(MainActivity.class,"onKey",String.class);
            ERROR=field(MainActivity.class,"error");ANS=field(MainActivity.class,"last");
            EXPR=field(MainActivity.class,"expr");NATURAL=field(MainActivity.class,"naturalDisplay");
            MODE=field(MainActivity.class,"mode");SKIN=field(MainActivity.class,"skin");
        }catch(Exception ex){throw new ExceptionInInitializerError(ex);}
    }
    static void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
    static final class Screen {
        final MainActivity activity=new MainActivity();
        final String model;
        Screen(String model,boolean natural)throws Exception{
            this.model=model;
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(activity,new Object[]{null});
            input("PROFILE:"+model);
            if(model.equals("CW"))input("APP:0");
            NATURAL.setBoolean(activity,natural);
        }
        void input(String...keys)throws Exception{
            for(String k:keys){
                try{KEY.invoke(activity,k);}
                catch(InvocationTargetException ex){throw new AssertionError(model+" input "+k,ex.getCause());}
            }
        }
        void result(double expected,String label)throws Exception{
            check(!ERROR.getBoolean(activity),label+" error source="+typed()+" output="+field(MainActivity.class,"output").get(activity));
            double actual=((Complex)ANS.get(activity)).re;
            check(Math.abs(actual-expected)<1e-8*Math.max(1,Math.abs(expected)),
                label+" got "+actual+" expected "+expected);
        }
        String typed()throws Exception{return EXPR.get(activity).toString();}
        String mode()throws Exception{return (String)MODE.get(activity);}
        CalculatorSkin skin()throws Exception{return (CalculatorSkin)SKIN.get(activity);}
        void run(String label,double value,String... keys)throws Exception{
            input(keys);input(model.equals("CW")?"EXE":"=");result(value,label);
        }
    }
    public static void main(String[] ignored)throws Exception{
        for(String profile:new String[]{"ES","CW"})for(boolean natural:new boolean[]{false,true}){
            Screen c=new Screen(profile,natural);
            c.run(profile+" MathIO="+natural+" grouping",1,"6","÷","2","(","1","+","2",")");
            c.input("AC");
            c.run(profile+" MathIO="+natural+" trigonometry",.5,"sin","3","0",")");
            c.input("AC");
            c.run(profile+" MathIO="+natural+" scientific exponent",.001,"1","×10ˣ","(-)","3");
            c.input("AC");
            c.run(profile+" MathIO="+natural+" factorial",120,"5","x!");
            c.input("AC");
            c.input("sin","3","0");
            String sourceBeforeExecute=c.typed();
            check(sourceBeforeExecute.equals(natural?"sin(30)":"sin(30"),
                profile+" MathIO="+natural+" own input structure, actual="+sourceBeforeExecute);
            c.input(profile.equals("CW")?"EXE":"=");
            c.result(.5,profile+" unclosed physical input evaluates from AST");
            check(c.typed().equals(sourceBeforeExecute),profile+" expression unchanged after EXE");
        }
        Screen cw=new Screen("CW",true);
        cw.input("HOME");check(cw.skin().isHomeOpen(),"CW HOME opens app selector");
        cw.input("APP:11");check(cw.mode().equals("RATIO"),"CW Ratio opens its actual app");
        cw.input("MENU_PICK:0");
        check(cw.skin().isGridOpen(),"Ratio displays coefficient editor");
        cw.input("BACK");
        check(cw.skin().isMenuOpen(),"BACK restores Ratio type menu");
        Screen es=new Screen("ES",true);
        check(es.mode().equals("COMP"),"Original ES starts COMP rather than CW HOME");
        System.out.println("PASS: "+checks+" v4.5 real UI keys use single AST for ES/CW MathIO/LineIO");
    }
}
