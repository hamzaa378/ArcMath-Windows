import com.novacalc.app.MainActivity;
import com.novacalc.app.math.MathIOEditingSession;
import java.lang.reflect.*;

/** Source-level MainActivity arrow-key and exact-display smoke tests. */
public final class V43MathUiTest {
    private static int checks;
    private static final Field SOURCE,CARET,SESSION,ERROR;
    private static final Method BOOT,KEY;
    static {
        try {
            SOURCE=field("expr");CARET=field("cursor");SESSION=field("mathIO");ERROR=field("error");
            BOOT=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            KEY=MainActivity.class.getDeclaredMethod("onKey",String.class);
            BOOT.setAccessible(true);KEY.setAccessible(true);
        }catch(Exception e){throw new ExceptionInInitializerError(e);}
    }
    static Field field(String name)throws Exception{
        Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static void yes(boolean test,String message){checks++;if(!test)throw new AssertionError(message);}
    static class Calculator {
        final MainActivity app=new MainActivity();
        Calculator(String profile)throws Exception{
            BOOT.invoke(app,new Object[]{null});press("PROFILE:"+profile);
            if(profile.equals("CW"))press("APP:0");
        }
        void press(String... keys)throws Exception {
            for(String k:keys)try{KEY.invoke(app,k);}
            catch(InvocationTargetException e){throw new AssertionError(k,e.getCause());}
        }
        String expr()throws Exception{return SOURCE.get(app).toString();}
        int caret()throws Exception{return CARET.getInt(app);}
        MathIOEditingSession session()throws Exception{return (MathIOEditingSession)SESSION.get(app);}
        boolean failed()throws Exception{return ERROR.getBoolean(app);}
    }
    public static void main(String[] args)throws Exception {
        for(String model:new String[]{"ES","CW"}){
            Calculator sample=new Calculator(model);
            sample.press("√","9");
            yes(sample.expr().equals("sqrt(9)"),model+" basic root entry");
            sample.press("RIGHT");
            yes(sample.caret()==sample.expr().length(),model+" arrow exits root without punctuation traversal");
            yes(sample.session().source().equals(sample.expr()),model+" authoritative AST retained after cursor move");
            sample.press("+","1",model.equals("ES")?"=":"EXE");
            yes(!sample.failed(),model+" root addition evaluates after arrow navigation");
            Calculator fraction=new Calculator(model);
            fraction.press("1","a b/c","2");
            String unchanged=fraction.expr();int before=fraction.session().undoDepth();
            fraction.press("UP","DOWN","LEFT","RIGHT");
            yes(fraction.expr().equals(unchanged),model+" navigation cannot corrupt fraction");
            yes(fraction.session().undoDepth()==before,model+" arrow keys do not create undo snapshots");
        }
        System.out.println("PASS: "+checks+" v4.3 MainActivity AST navigation assertions");
    }
}
