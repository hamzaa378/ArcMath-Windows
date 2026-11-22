import com.novacalc.app.MainActivity;
import com.novacalc.app.math.NaturalMathLayout;
import java.lang.reflect.*;
import java.util.Objects;

/** Actual MainActivity.onKey dispatch under Android signature stubs; not an emulator test. */
public final class V37MathUiTest {
    static int count;
    static final Method boot,key;
    static final Field expression,caret,answer,failed;
    static {
        try {
            boot=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);boot.setAccessible(true);
            key=MainActivity.class.getDeclaredMethod("onKey",String.class);key.setAccessible(true);
            expression=field("expr");caret=field("cursor");answer=field("output");failed=field("error");
        }catch(Exception ex){throw new ExceptionInInitializerError(ex);}
    }
    static Field field(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;}
    static void ok(boolean b,String msg){count++;if(!b)throw new AssertionError(msg);}
    static void eq(Object expected,Object found,String msg){ok(Objects.equals(expected,found),msg+" expected="+expected+" got="+found);}
    static class Session {
        final MainActivity app=new MainActivity();
        Session(String profile)throws Exception {boot.invoke(app,new Object[]{null});press("PROFILE:"+profile);if(profile.equals("CW"))press("APP:0");}
        void press(String... names)throws Exception{for(String name:names)try{key.invoke(app,name);}catch(InvocationTargetException ex){throw new AssertionError("key: "+name,ex.getCause());}}
        String text()throws Exception{return expression.get(app).toString();}
        String output()throws Exception{return (String)answer.get(app);}
        int cursor()throws Exception{return caret.getInt(app);}
        boolean error()throws Exception{return failed.getBoolean(app);}
    }
    static void run()throws Exception {
        for(String profile:new String[]{"ES","CW"}){
            Session sin=new Session(profile);
            sin.press("sin");eq("sin()",sin.text(),profile+" unary key creates a complete natural template");
            eq(4,sin.cursor(),profile+" caret enters sine argument");
            sin.press("3","0");eq("sin(30)",sin.text(),profile+" argument is edited, not appended outside");
            sin.press(profile.equals("ES")?"=":"EXE");
            ok(!sin.error()&&(sin.output().contains("0.5")||sin.output().contains("1/2")),profile+" evaluates sine template");
            Session log=new Session(profile);log.press("log","1","0","0",profile.equals("ES")?"=":"EXE");
            eq("log(100)",log.text(),profile+" natural log10 template");
            ok(!log.error()&&log.output().contains("2"),profile+" log result");
            Session unfinished=new Session(profile);unfinished.press("sin","3","0");
            eq("sin(30)",unfinished.text(),profile+" closing syntax already owned by template");
            Session nest=new Session(profile);nest.press("√","sin","3","0");
            eq("sqrt(sin(30))",nest.text(),profile+" nested function inside root");
            ok(NaturalMathLayout.layout(nest.text(),nest.cursor(),24).containsCaret(),profile+" nested caret drawn");
            nest.press("DEL");eq("sqrt(sin(3))",nest.text(),profile+" DEL edits argument safely");
            nest.press("DEL");eq("sqrt(sin())",nest.text(),profile+" DEL leaves inner template intact");
            nest.press("DEL");eq("sqrt()",nest.text(),profile+" DEL at empty child removes complete child");
            Session shift=new Session(profile);shift.press("SHIFT","sin","3","0");
            eq("asin(30)",shift.text(),profile+" inverse trig is structured and editable");
        }
        for(String profile:new String[]{"ES","CW"}){
            Session ten=new Session(profile);
            ten.press("SHIFT","log","2");
            eq("10^(2)",ten.text(),profile+" SHIFT log produces 10 power slot");
            ten.press(profile.equals("ES")?"=":"EXE");
            ok(!ten.error()&&ten.output().contains("100"),profile+" ten power evaluates");
            Session e=new Session(profile);e.press("SHIFT","ln","2");
            eq("exp(2)",e.text(),profile+" SHIFT ln yields editable exponential");
            ok(NaturalMathLayout.layout(e.text(),e.cursor(),24).glyphs.stream().anyMatch(g->g.text.equals("e")),
                profile+" exponential displayed as e power");
            Session second=new Session(profile);second.press("2","SHIFT","x²");
            eq(profile.equals("ES")?"2^(3)":"2log()",second.text(),
                profile+" uses its own SHIFT x² legend and function");
        }
        Session mistake=new Session("CW");
        mistake.press("1","4","÷","0","×","2","EXE");
        ok(mistake.error(),"CW division by zero enters error state");
        mistake.press("OK");
        ok(!mistake.error(),"CW OK returns to source edit after error");
        eq(3,mistake.cursor(),"CW error cursor targets zero denominator");
        mistake.press("1");
        eq("14÷10×2",mistake.text(),"CW user corrects original expression in place");
        mistake.press("EXE");
        ok(!mistake.error()&&(mistake.output().contains("2.8")||mistake.output().contains("14/5")),"corrected expression calculates");
        Session mistakeBack=new Session("CW");
        mistakeBack.press("1","÷","0","EXE","BACK");
        ok(!mistakeBack.error(),"CW BACK also recovers Math ERROR");
        Session mistakeAc=new Session("CW");
        mistakeAc.press("1","÷","0","EXE","AC");
        eq("1÷0",mistakeAc.text(),"CW AC returns to the expression instead of clearing it");
        Session esError=new Session("ES");
        esError.press("1","÷","0","=","LEFT");
        ok(!esError.error(),"ES REPLAY arrow returns to error source");
        System.out.println("PASS: "+count+" v3.7 MainActivity MathIO key-path assertions");
    }
    public static void main(String[] args)throws Exception{run();}
}
