import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import android.graphics.RectF;
import java.util.*;
import java.lang.reflect.*;

/** Production UI: actual two-key sequences, rendered legends and resulting LCD. */
public final class V47DmsPhysicalUiTest {
    static int assertions;
    static void check(boolean yes,String message){assertions++;if(!yes)throw new AssertionError(message);}
    static Object get(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static final class Session{
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Session(String profile)throws Exception{
            Method m=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);m.setAccessible(true);
            m.invoke(app,new Object[]{null});
            skin=(CalculatorSkin)get(app,"skin");key("PROFILE:"+profile);
        }
        void key(String key)throws Exception{
            Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);
            try{m.invoke(app,key);}catch(InvocationTargetException e){throw new AssertionError("key "+key,e.getCause());}
        }
        void press(String...keys)throws Exception{for(String k:keys)key(k);}
        String expression()throws Exception{return ((StringBuilder)get(app,"expr")).toString();}
        String output()throws Exception{return (String)get(app,"output");}
        Complex last()throws Exception{return (Complex)get(app,"last");}
        Map<String,Object> keys()throws Exception{
            @SuppressWarnings("unchecked") List<Object> all=(List<Object>)get(skin,"keys");
            Map<String,Object> keys=new HashMap<>();
            for(Object key:all)keys.put((String)get(key,"action"),key);
            return keys;
        }
    }
    static void legend(Session session,String id,String expected)throws Exception{
        Object key=session.keys().get(id);
        check(key!=null,"Key "+id+" must be painted");
        check(expected.equals(get(key,"shifted")),id+" secondary legend should be "+expected+" not "+get(key,"shifted"));
    }
    public static void main(String[] ignored)throws Exception{
        Session cw=new Session("CW");cw.press("APP:0");
        legend(cw,"+","°′″");legend(cw,")",",");
        legend(cw,"7","π");legend(cw,"8","e");legend(cw,"9","i");
        for(String[] entry:new String[][]{{"4","A"},{"5","B"},{"6","C"},{"1","D"},
            {"2","E"},{"3","F"},{"0","x"},{".","y"},{"×10ˣ","z"}})
            legend(cw,entry[0],entry[1]);
        legend(cw,"x²","log");legend(cw,"log□","ln");
        cw.press("2","SHIFT","+","2","0","SHIFT","+","3","0","SHIFT","+");
        check("2°20°30°".equals(cw.expression()),"CW physical DMS sequence inserted into AST source: "+cw.expression());
        cw.key("EXE");
        check(Math.abs(cw.last().re-(2+20d/60+30d/3600))<1e-10,"CW executed DMS numerically");
        check("2°20′30″".equals(cw.output()),"CW shows real DMS result on LCD: "+cw.output());
        cw.press("AC","SHIFT",")");
        check(",".equals(cw.expression()),"CW physical comma is SHIFT right-paren");
        // Both line-style and MathIO retain the same SHIFT+plus token.
        Session es=new Session("ES");
        legend(es,"×","nPr");legend(es,"÷","nCr");
        es.press("2","°′″","2","0","°′″","3","0","°′″");
        check("2°20°30°".equals(es.expression()),"ES dedicated DMS key is direct insertion");
        es.key("=");
        check("2°20′30″".equals(es.output()),"ES DMS LCD result: "+es.output());
        for(Session s:new Session[]{cw,es}){
            Object first=s.keys().get("x²"),second=s.keys().get("log□");
            check(first!=null&&second!=null,"Both mathematical symbol keys remain visible");
            RectF a=(RectF)get(first,"area"),b=(RectF)get(second,"area");
            check(a.right<=b.left||b.right<=a.left||a.bottom<=b.top||b.bottom<=a.top,
                "Mathematical key hit boxes cannot collide");
        }
        System.out.println("PASS: "+assertions+" production UI DMS/legend/math-key assertions");
    }
}
