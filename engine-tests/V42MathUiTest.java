import com.novacalc.app.MainActivity;
import com.novacalc.app.math.MathIOEditingSession;
import java.lang.reflect.*;

/** Real MainActivity event routing with Android JVM stubs, not a device test. */
public final class V42MathUiTest {
    static int checks;
    static Field source,answer,session,error;
    static Method boot,key;
    static {
        try {
            source=field("expr");answer=field("output");session=field("mathIO");error=field("error");
            boot=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            key=MainActivity.class.getDeclaredMethod("onKey",String.class);
            boot.setAccessible(true);key.setAccessible(true);
        }catch(Exception e){throw new ExceptionInInitializerError(e);}
    }
    static Field field(String value)throws Exception {
        Field f=MainActivity.class.getDeclaredField(value);f.setAccessible(true);return f;
    }
    static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    static final class Calculator {
        final MainActivity app=new MainActivity();
        Calculator(String profile)throws Exception{
            boot.invoke(app,new Object[]{null});press("PROFILE:"+profile);
            if(profile.equals("CW"))press("APP:0");
        }
        void press(String... keys)throws Exception {
            for(String k:keys)try{key.invoke(app,k);}
            catch(InvocationTargetException e){throw new AssertionError("Key "+k,e.getCause());}
        }
        String expression()throws Exception{return source.get(app).toString();}
        String output()throws Exception{return (String)answer.get(app);}
        MathIOEditingSession tree()throws Exception{return (MathIOEditingSession)session.get(app);}
        boolean failed()throws Exception{return error.getBoolean(app);}
    }
    public static void main(String[] args)throws Exception{
        for(String model:new String[]{"ES","CW"}){
            String enter=model.equals("ES")?"=":"EXE";
            Calculator original=new Calculator(model);
            original.press("1","2","3","x²");
            check(original.expression().equals("123^(2)"),model+" square uses structural template");
            check(original.tree().source().equals(original.expression()),model+" AST authoritative after power");
            original.press(enter);
            check(!original.failed()&&original.output().contains("15129"),model+" structural square evaluates");
            Calculator deletion=new Calculator(model);
            deletion.press("√","sin","3","0","DEL","DEL","DEL");
            check(deletion.expression().equals("sqrt()"),model+" empty inner template deletes atomically");
            Calculator indexed=new Calculator(model);
            indexed.press("SHIFT",model.equals("ES")?"xʸ":"√","3","RIGHT","8",enter);
            check(!indexed.failed()&&indexed.output().contains("2"),model+" indexed root function retained");
            Calculator logarithm=new Calculator(model);
            logarithm.press("log□","4","RIGHT","2",enter);
            check(!logarithm.failed()&&logarithm.output().contains("1/2"),model+" exact base logarithm output");
            Calculator recovery=new Calculator(model);
            recovery.press("2","+","3","SHIFT","DEL","sin");
            check(recovery.expression().equals("2+sin(3)"),model+" INS wraps AST argument");
        }
        System.out.println("PASS: "+checks+" v4.2 real-key AST and exact result checks");
    }
}
