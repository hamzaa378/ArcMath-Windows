import com.novacalc.app.MainActivity;
import java.lang.reflect.*;
import java.util.Objects;

/** Production key-dispatcher acceptance, executed against Android test doubles. */
public final class V38MathSelectionUiTest {
    private static int assertions;
    private static void ok(boolean condition,String reason){assertions++;if(!condition)throw new AssertionError(reason);}
    private static void eq(Object a,Object b,String why){ok(Objects.equals(a,b),why+" expected="+a+" actual="+b);}
    private static Field field(String name)throws Exception{
        Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static class Session {
        final MainActivity app=new MainActivity();
        final Method key=MainActivity.class.getDeclaredMethod("onKey",String.class);
        final Field expr=field("expr"),caret=field("cursor"),from=field("mathSelectionFrom"),to=field("mathSelectionTo"),output=field("output");
        Session(String profile)throws Exception{
            Method boot=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            boot.setAccessible(true);key.setAccessible(true);boot.invoke(app,new Object[]{null});
            press("PROFILE:"+profile);if(profile.equals("CW"))press("APP:0");
        }
        void press(String... keys)throws Exception{
            for(String k:keys)try{key.invoke(app,k);}catch(InvocationTargetException e){throw new AssertionError("key "+k,e.getCause());}
        }
        String text()throws Exception{return expr.get(app).toString();}
        int cursor()throws Exception{return caret.getInt(app);}
        int from()throws Exception{return from.getInt(app);}
        int to()throws Exception{return to.getInt(app);}
        String output()throws Exception{return (String)output.get(app);}
    }
    static void run()throws Exception{
        for(String profile:new String[]{"ES","CW"}){
            Session s=new Session(profile);
            s.press("sin","3","0");eq("sin(30)",s.text(),"function input "+profile);
            s.press("MATHIO_SELECT:4:6");eq(4,s.from(),"selected start");eq(6,s.to(),"selected end");
            s.press("4","5");eq("sin(45)",s.text(),"selection replaced then typing continues");
            eq(-1,s.from(),"selection cleared after edit");
            s.press("MATHIO_CARET:4");eq(4,s.cursor(),"direct LCD placement");
            s.press("DEL");eq("sin(45)",s.text(),"at slot beginning DEL leaves protected syntax intact");
            s.press("MATHIO_SELECT:4:6","DEL");eq("sin()",s.text(),"selection delete inside function");
            s.press("MATHIO_CARET:4","7");eq("sin(7)",s.text(),"caret inside empty slot");
            Session formula=new Session(profile);
            formula.press("a b/c","7","RIGHT","6");
            eq("(7)/(6)",formula.text(),"physical fraction entry");
            formula.press("MATHIO_SELECT:0:7","√");
            eq("sqrt((7)/(6))",formula.text(),"selected fraction wrapped by physical root key");
            Session replace=new Session(profile);
            replace.press("1","2","+","3","4");
            replace.press("MATHIO_ATOM:1");
            eq(0,replace.from(),"atom selection source start");eq(2,replace.to(),"atom selection source end");
            replace.press("DEL");eq("+34",replace.text(),"selected atom removed");
            Session selectedArrows=new Session(profile);
            selectedArrows.press("1","2","+","3","4","MATHIO_SELECT:0:2","RIGHT");
            eq(2,selectedArrows.cursor(),"right collapses selected range");
            selectedArrows.press("MATHIO_SELECT:0:2","LEFT");
            eq(0,selectedArrows.cursor(),"left collapses selected range");
            Session cross=new Session(profile);
            cross.press("a b/c","7","RIGHT","6");
            cross.press("MATHIO_SELECT:2:5");
            eq(0,cross.from(),"partial syntax selection expands left");
            eq(7,cross.to(),"partial syntax selection expands right");
            cross.press("DEL");eq("",cross.text(),"selection spanning bar deletes whole fraction");
        }
        System.out.println("PASS: "+assertions+" v3.8 MathIO production key-dispatch assertions");
    }
    public static void main(String[] args)throws Exception{run();}
}
