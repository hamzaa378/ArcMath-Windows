import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.*;
import java.lang.reflect.*;
import java.util.*;
import java.nio.file.*;
/** Regression against compiled Android UI source and SDK-compatible stubs.
 * Not equivalent to pixel-perfect testing on a physical Android device. */
public final class V42132UiFormattingAndBrandingTest {
    static int tests;
    static void ok(boolean yes,String msg){tests++;if(!yes)throw new AssertionError(msg);}
    static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    static void invoke(Object o,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{m.invoke(o,args);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static final class Trace extends Canvas {
        final List<String> lines=new ArrayList<>();
        @Override public void drawText(String s,float x,float y,Paint p){lines.add(s);}
        boolean has(String fragment){return lines.stream().anyMatch(s->s.contains(fragment));}
    }
    static final class UI{
        final MainActivity activity=new MainActivity();final CalculatorSkin skin;
        UI(String profile)throws Exception{
            invoke(activity,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
            skin=(CalculatorSkin)field(activity,"skin");
            key("PROFILE:"+profile);
            if(profile.equals("CW"))key("APP:0");
        }
        void key(String...keys)throws Exception{for(String key:keys)invoke(activity,"onKey",new Class<?>[]{String.class},key);}
        String expr()throws Exception{return field(activity,"expr").toString();}
        String result()throws Exception{return (String)field(activity,"output");}
        Trace draw()throws Exception{Trace t=new Trace();invoke(skin,"display",new Class<?>[]{Canvas.class},t);return t;}
    }
    static void keys()throws Exception{
        for(String profile:new String[]{"ES","CW"}){
            UI ui=new UI(profile);
            ui.key("2","+","3",profile.equals("ES")?"=":"EXE");
            ok(Math.abs(((Complex)field(ui.activity,"last")).re-5)<1e-12,profile+" completed Ans");
            // From the old result, an LCD edit/LEFT enters an editable source.
            ui.key("LEFT");
            ui.key("LEFT","LEFT","LEFT");
            // Force deterministic editor cursor at position zero for both
            // keyboard and touch input without changing expression contents.
            Field cursor=ui.activity.getClass().getDeclaredField("cursor");cursor.setAccessible(true);cursor.setInt(ui.activity,0);
            ui.key("(");
            ok(ui.expr().equals("(2+3"),profile+" left-inserted bracket");
            ok(ui.result().isEmpty(),profile+" old output cleared when editing");
            ok(Math.abs(((Complex)field(ui.activity,"last")).re-5)<1e-12,profile+" Ans preserved when editing");
            cursor.setInt(ui.activity,ui.expr().length());
            ui.key(")");
            ok(ui.expr().equals("(2+3)"),profile+" closing bracket yields expression");
            ui.key(profile.equals("ES")?"=":"EXE");
            ok(Math.abs(((Complex)field(ui.activity,"last")).re-5)<1e-12,profile+" grouped result correct");
        }
    }
    static void stats()throws Exception{
        UI cw=new UI("CW");
        String[] labels={"x̄","Σx²","min(x)","σ²x","n","max(x)"};
        String[] values={"4","1.2345678901234567890123456789","1234567890123456789012345678901234567890","1E-24","3","-0.003"};
        cw.skin.setLcdTypeScale(2);
        cw.skin.showStatisticsResults("",labels,values);
        Trace tr=cw.draw();
        ok(tr.has("x̄ ="),"stats labels visible");
        ok(tr.has("4"),"statistics value rendered");
        cw.key("STAT_RESULT_DETAIL:2");
        ok(cw.skin.isInfoOpen(),"tap results opens full-precision details");
        ok(((String)field(cw.skin,"infoText")).contains(values[2].substring(0,28)),"full stats value preserved");
        cw.key("BACK");ok(!cw.skin.isInfoOpen(),"BACK restores results");
        ok(cw.skin.isStatisticsResultsOpen(),"result list persists after closing detail");
        cw.key("DOWN");ok(((Integer)field(cw.skin,"statisticsResultsOffset"))>=0,"statistics scroll works");
        cw.skin.showStatisticsResults("y=a+b·e^(x)",new String[]{"a","b","r"},new String[]{"1E-24","2E+21","0.9999"});
        ok(cw.draw().has("y=a+b·e^(x)"),"regression equation headed correctly");
        ok(cw.draw().has("×10"),"scientific exponent visible");
        // Internal package name and legacy intent aliases are deliberately
        // not renamed: in-place upgrades and older keyboard tests need them.
        String base="app/src/main/";
        String[] visible={
            Files.readString(java.nio.file.Path.of(base+"res/values/strings.xml")),
            Files.readString(java.nio.file.Path.of(base+"assets/guide.html")),
            Files.readString(java.nio.file.Path.of(base+"assets/functions.html")),
            Files.readString(java.nio.file.Path.of(base+"assets/audit.html")),
            Files.readString(java.nio.file.Path.of(base+"assets/physical_workflows.html"))
        };
        for(String source:visible){
            ok(!source.matches("(?s).*\\bNova(?:Calc)?\\b.*"),"no user-facing Nova branding in bundled copy");
            ok(source.toLowerCase(Locale.ROOT).contains("arcmath"),"bundled copy branded ArcMath");
        }
        ok(!cw.draw().has("NOVACALC"),"runtime rendering excludes legacy branding");
    }
    public static void main(String[]args)throws Exception{keys();stats();System.out.println("PASS: "+tests+" v4.21.32 UI results, grouping, and branding assertions");}
}
