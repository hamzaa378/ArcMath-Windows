import com.novacalc.app.MainActivity;
import com.novacalc.app.math.MathIOEditingSession;
import java.lang.reflect.*;

/** Real application key dispatcher, exercised with the Android JVM stubs. */
public final class V41MathUiTest {
    static int checks;
    static final Field SOURCE,OUTPUT,ERROR,DOCUMENT;
    static final Method BOOT,KEY;
    static {
        try {
            SOURCE=field("expr");OUTPUT=field("output");ERROR=field("error");DOCUMENT=field("mathIO");
            BOOT=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            KEY=MainActivity.class.getDeclaredMethod("onKey",String.class);
            BOOT.setAccessible(true);KEY.setAccessible(true);
        }catch(Exception exception){throw new ExceptionInInitializerError(exception);}
    }
    static Field field(String name)throws Exception{
        Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static void yes(boolean success,String message){checks++;if(!success)throw new AssertionError(message);}
    static class Session {
        final MainActivity app=new MainActivity();
        Session(String profile)throws Exception{
            BOOT.invoke(app,new Object[]{null});press("PROFILE:"+profile);
            if(profile.equals("CW"))press("APP:0");
        }
        void press(String... keys)throws Exception{
            for(String name:keys){
                try{KEY.invoke(app,name);}catch(InvocationTargetException error){
                    throw new AssertionError("Key dispatch failed for "+name,error.getCause());
                }
            }
        }
        String expr()throws Exception{return SOURCE.get(app).toString();}
        String answer()throws Exception{return (String)OUTPUT.get(app);}
        MathIOEditingSession tree()throws Exception{return (MathIOEditingSession)DOCUMENT.get(app);}
        boolean error()throws Exception{return ERROR.getBoolean(app);}
    }
    public static void main(String[] args)throws Exception{
        for(String model:new String[]{"ES","CW"}){
            String evaluate=model.equals("ES")?"=":"EXE";
            Session numbers=new Session(model);
            numbers.press("3","0","+","2","1");
            yes(numbers.expr().equals("30+21"),model+" keypad merges adjacent digits");
            yes(numbers.tree().source().equals(numbers.expr()),model+" AST drives visible MathIO expression");
            numbers.press(evaluate);
            yes(!numbers.error()&&numbers.answer().contains("51"),model+" AST numeric evaluation");
            Session frac=new Session(model);
            frac.press("3","a b/c","4");
            yes(frac.expr().equals("(3)/(4)"),model+" selected preceding numerator in the AST");
            frac.press(evaluate);
            yes(!frac.error()&&(frac.answer().contains("3/4")||frac.answer().contains("0.75")),model+" fraction result");
            Session power=new Session(model);
            power.press("2","xʸ","3");
            yes(power.expr().equals("2^(3)"),model+" AST superscript entry");
            power.press(evaluate);
            yes(!power.error()&&power.answer().contains("8"),model+" power result");
            Session selectedRoot=new Session(model);
            selectedRoot.press("9","MATHIO_SELECT:0:1","√");
            yes(selectedRoot.expr().equals("sqrt(9)"),model+" selected root uses structural wrapper");
            selectedRoot.press(evaluate);
            yes(!selectedRoot.error()&&selectedRoot.answer().contains("3"),model+" selected-root evaluation");
            Session selectedLog=new Session(model);
            selectedLog.press("8","MATHIO_SELECT:0:1","log□","2");
            yes(selectedLog.expr().equals("logab(2,8)"),model+" selected base-log owns two slots");
            selectedLog.press(evaluate);
            yes(!selectedLog.error()&&selectedLog.answer().contains("3"),model+" selected base-log result");
            Session selectedPower=new Session(model);
            selectedPower.press("9","MATHIO_SELECT:0:1","xʸ","2");
            yes(selectedPower.expr().equals("(9)^(2)"),model+" selected power owns exponent slot");
            selectedPower.press(evaluate);
            yes(!selectedPower.error()&&selectedPower.answer().contains("81"),model+" selected power result");
            Session nested=new Session(model);
            nested.press("√","a b/c","1","RIGHT","2");
            yes(nested.expr().equals("sqrt((1)/(2))"),model+" nested MathIO AST templates");
            nested.press(evaluate);
            yes(!nested.error(),model+" nested AST result");
        }
        System.out.println("PASS: "+checks+" v4.1 live-key AST integration checks");
    }
}
