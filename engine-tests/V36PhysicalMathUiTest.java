import com.novacalc.app.MainActivity;
import java.lang.reflect.*;
import java.util.Objects;

/** Key-dispatcher traces, not physical-device tests. */
public final class V36PhysicalMathUiTest {
    private static int assertions;
    private static final Method BOOT,KEY;
    private static final Field EXPR,CURSOR,OUTPUT;
    static{
        try{
            BOOT=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);BOOT.setAccessible(true);
            KEY=MainActivity.class.getDeclaredMethod("onKey",String.class);KEY.setAccessible(true);
            EXPR=field("expr");CURSOR=field("cursor");OUTPUT=field("output");
        }catch(Exception e){throw new ExceptionInInitializerError(e);}
    }
    private static Field field(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;}
    private static void eq(Object e,Object a,String m){assertions++;if(!Objects.equals(e,a))throw new AssertionError(m+": expected="+e+" got="+a);}
    private static void ok(boolean v,String m){assertions++;if(!v)throw new AssertionError(m);}
    private static class Session {
        final MainActivity app=new MainActivity();
        Session(String... keys)throws Exception{BOOT.invoke(app,new Object[]{null});for(String k:keys)key(k);}
        void key(String k)throws Exception{
            try{KEY.invoke(app,k);}catch(InvocationTargetException e){throw new AssertionError("key "+k,e.getCause());}
        }
        String text()throws Exception{return EXPR.get(app).toString();}
        int cursor()throws Exception{return CURSOR.getInt(app);}
        String result()throws Exception{return (String)OUTPUT.get(app);}
    }
    public static void main(String[] args)throws Exception{
        Session cw=new Session("PROFILE:CW","APP:0","a b/c","1","RIGHT","2");
        eq("(1)/(2)",cw.text(),"CW fraction key creates real numerator/denominator");
        cw.key("UP");eq(2,cw.cursor(),"CW moves vertically from denominator to numerator");
        cw.key("RIGHT");cw.key("RIGHT");cw.key("RIGHT");eq(cw.text().length(),cw.cursor(),"CW leaves finished fraction");
        cw.key("=");ok(cw.result().contains("1/2")||cw.result().contains("0.5"),"CW fraction evaluates");
        Session es=new Session("PROFILE:ES","log□","2","RIGHT","8");
        eq("logab(2,8)",es.text(),"ES physical log-base path inserts MathIO slots");
        es.key("=");ok(es.result().contains("3"),"ES base logarithm evaluates");
        Session esRoot=new Session("PROFILE:ES","SHIFT","xʸ","3","RIGHT","8");
        eq("nroot(3,8)",esRoot.text(),"ES SHIFT x-power enters indexed radical");
        esRoot.key("=");ok(esRoot.result().contains("2"),"ES indexed radical evaluates");
        Session cwRoot=new Session("PROFILE:CW","APP:0","SHIFT","√","3","RIGHT","8");
        eq("nroot(3,8)",cwRoot.text(),"CW SHIFT root enters indexed radical");
        cwRoot.key("EXE");ok(cwRoot.result().contains("2"),"CW indexed radical evaluates");
        Session cwAbs=new Session("PROFILE:CW","APP:0","SHIFT","(-)","7");
        eq("abs(7)",cwAbs.text(),"CW SHIFT negative key creates editable Abs bars");
        cwAbs.key("EXE");ok(cwAbs.result().contains("7"),"CW Abs evaluates");
        Session ins=new Session("PROFILE:CW","APP:0","2","+","3","SHIFT","DEL","sin");
        eq("2+sin(3)",ins.text(),"CW INS + trig wraps preceding atom");
        Session nested=new Session("PROFILE:CW","APP:0","√","a b/c","1","RIGHT","2");
        eq("sqrt((1)/(2))",nested.text(),"CW nested fraction in square root");
        nested.key("DEL");eq("sqrt((1)/())",nested.text(),"DEL only removes denominator value");
        nested.key("DEL");eq("sqrt((1)/())",nested.text(),"DEL on denominator boundary retains structure");
        nested.key("RIGHT");nested.key("3");eq("sqrt((1)/(3))",nested.text(),"re-entry into denominator remains possible");
        nested.key("RIGHT");nested.key("RIGHT");eq(nested.text().length(),nested.cursor(),"nested caret can exit both templates");
        System.out.println("PASS: "+assertions+" production MathIO key-dispatcher assertions");
    }
}
