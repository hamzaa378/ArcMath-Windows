import com.novacalc.app.MainActivity;
import com.novacalc.app.math.Complex;
import java.lang.reflect.*;
import java.util.*;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.Canvas;
import android.graphics.Paint;

/** Actual MainActivity production key-dispatch checks with Android JVM stubs.
 * Verifies full-precision Ans is used after EXE, not the old expression text.
 */
public final class V4194AnsContinuationUiTest {
    static int assertions;
    static void ok(boolean condition,String context){
        assertions++;if(!condition)throw new AssertionError(context);
    }
    static Object field(Object object,String name)throws Exception {
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static void set(Object object,String name,Object value)throws Exception {
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);f.set(object,value);
    }
    static final class Readout extends Canvas {
        final List<String> words=new ArrayList<>();
        @Override public void drawText(String value,float x,float y,Paint paint){words.add(value);}
        boolean hasAns(){return words.stream().anyMatch(s->s.contains("Ans"));}
    }
    static final class Calculator {
        final MainActivity app=new MainActivity();
        final Method press;
        Calculator(String profile,boolean natural)throws Exception {
            Method onCreate=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            onCreate.setAccessible(true);onCreate.invoke(app,(Object)null);
            press=MainActivity.class.getDeclaredMethod("onKey",String.class);press.setAccessible(true);
            key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:0");
            set(app,"naturalDisplay",natural);
        }
        void key(String input)throws Exception {
            try{press.invoke(app,input);}catch(InvocationTargetException ex){throw new AssertionError(input,ex.getCause());}
        }
        void keys(String...inputs)throws Exception {for(String key:inputs)key(key);}
        String expression()throws Exception{return field(app,"expr").toString();}
        String output()throws Exception{return (String)field(app,"output");}
        double ans()throws Exception{return ((Complex)field(app,"last")).re;}
        void result(double expected,String description)throws Exception {
            ok(Math.abs(ans()-expected)<1e-10,description+": got "+ans()+" ("+output()+")");
        }
        @SuppressWarnings("unchecked")
        void register(double value)throws Exception{
            ok(Math.abs(((Map<String,Complex>)field(app,"vars")).get("ans").re-value)<1e-10,
                "Ans register lost precision: "+value);
        }
    }
    static void test(String profile,boolean natural)throws Exception {
        String label=profile+(natural?"/MathI":"/LineI");
        Calculator c=new Calculator(profile,natural);
        c.keys("2","+","3","=");c.result(5,label+" initial calculation");
        String original=c.expression();ok(original.contains("2")&&original.contains("3"),label+" original input kept for history");
        c.key("×");ok(c.expression().equals("ans×"),label+" operator starts Ans, not old expression: "+c.expression());
        ok(c.output().isEmpty(),label+" stale result not shown during editing");
        CalculatorSkin skin=(CalculatorSkin)field(c.app,"skin");
        skin.setSizeForTest(420,875);
        Method draw=CalculatorSkin.class.getDeclaredMethod("display",Canvas.class);
        draw.setAccessible(true);
        Readout readout=new Readout();draw.invoke(skin,readout);
        ok(readout.hasAns(),label+" physical LCD spells Ans with a capital A");
        c.keys("4","=");c.result(20,label+" continuation gives 5*4");c.register(20);
        c.keys("÷","5","=");c.result(4,label+" second operator continues exact result");
        c.keys("×","5","=");c.result(20,label+" restore the previous value for next checks");
        ok(!c.expression().contains("2+3"),label+" no previous input appended");
        c.key("+");ok(c.expression().equals("ans+"),label+" second continuation uses Ans");
        c.keys("7","=");c.result(27,label+" second chain result");
        c.key("÷");ok(c.expression().equals("ans÷"),label+" division uses Ans");
        c.keys("9","=");c.result(3,label+" third chain result");
        c.key("9");ok(c.expression().equals("9"),label+" numeric key replaces completed calculation");
        c.key("=");c.result(9,label+" fresh numeric answer");
        c.keys("Ans","+","1","=");c.result(10,label+" explicit Ans from result");
        c.key("−");ok(c.expression().equals("ans−"),label+" binary subtraction carries Ans");
        c.keys("2","=");c.result(8,label+" subtraction from Ans");
        c.keys("(-)","3","=");c.result(-3,label+" unary negative begins fresh expression");
        c.key("AC");ok(c.expression().isEmpty(),label+" AC clears expression");c.register(-3);
        c.keys("Ans","+","4","=");c.result(1,label+" AC preserves Ans value");
        // Numeric precision: no conversion through displayed, rounded string.
        c.keys("AC","1","÷","3","=");c.result(1d/3,label+" fractional Ans");
        c.keys("×","3","=");c.result(1d,label+" full precision Ans, not displayed rounding");
        // An error must never mark its bad input as a valid result continuation.
        c.keys("AC","8","÷","0","=");
        ok((Boolean)field(c.app,"error"),label+" divide by zero flags error");
        ok(!(Boolean)field(c.app,"postResultReady"),label+" error clears pending continuation");
        c.key("AC"); // CW error recovery retains the formula for correction.
        if(profile.equals("CW")||profile.equals("ENHANCED"))c.key("AC");
        c.keys("4","+","4","=");
        c.result(8,label+" recovery after error");
        Calculator manual=new Calculator(profile,natural);
        manual.keys("3","×","4","=");manual.result(12,label+" manual example initial");
        manual.keys("÷","3","0","=");manual.result(.4,label+" Casio Ans÷30 example");
        // This should also work for the powered expression editor in MathI.
        c.key("x²");
        ok(c.expression().toLowerCase(Locale.ROOT).contains("ans"),label+" square uses Ans, not old input");
        c.key("=");c.result(64,label+" square of prior answer");
    }
    public static void main(String[] args)throws Exception{
        for(String profile:new String[]{"ES","CW","ENHANCED"})for(boolean natural:new boolean[]{true,false})test(profile,natural);
        System.out.println("PASS: "+assertions+" v4.19.4 Ans-continuation assertions across ES/CW/Enhanced and MathI/LineI");
    }
}
