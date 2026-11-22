import com.novacalc.app.MainActivity;
import com.novacalc.app.math.Complex;
import java.lang.reflect.*;

/** Real app key-dispatch regression under Android test stubs. */
public final class V44AstMathUiTest {
    private static int assertions;
    private static final Field EXPR=field("expr"),OUTPUT=field("output"),ANSWER=field("last"),ERR=field("error"),NATURAL=field("naturalDisplay");
    private static final Method ONCREATE=method("onCreate",android.os.Bundle.class),KEY=method("onKey",String.class);
    private static Field field(String n){try{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);return f;}
        catch(Exception e){throw new ExceptionInInitializerError(e);}}
    private static Method method(String n,Class<?> type){try{Method m=MainActivity.class.getDeclaredMethod(n,type);m.setAccessible(true);return m;}
        catch(Exception e){throw new ExceptionInInitializerError(e);}}
    private static void check(boolean condition,String label){assertions++;if(!condition)throw new AssertionError(label);}
    private static final class Calc {
        final MainActivity app=new MainActivity();final String model;
        Calc(String model,boolean mathIO)throws Exception{
            this.model=model;ONCREATE.invoke(app,new Object[]{null});press("PROFILE:"+model);
            if(model.equals("CW"))press("APP:0");
            NATURAL.setBoolean(app,mathIO);
        }
        void press(String... keys)throws Exception{
            for(String k:keys)try{KEY.invoke(app,k);}
            catch(InvocationTargetException ex){throw new AssertionError(model+" key "+k,ex.getCause());}
        }
        String expression()throws Exception{return EXPR.get(app).toString();}
        String output()throws Exception{return (String)OUTPUT.get(app);}
        double value()throws Exception{return ((Complex)ANSWER.get(app)).re;}
        boolean failed()throws Exception{return ERR.getBoolean(app);}
    }
    public static void main(String[] ignored)throws Exception{
        for(String model:new String[]{"ES","CW"})for(boolean natural:new boolean[]{true,false}){
            String execute=model.equals("ES")?"=":"EXE";
            Calc scientific=new Calc(model,natural);
            scientific.press("1","×10ˣ","(-)","3");
            check("1E-3".equals(scientific.expression()),model+" MathI="+natural+" EXP input source");
            scientific.press(execute);
            check(!scientific.failed()&&Math.abs(scientific.value()-.001)<1e-10,
                model+" MathI="+natural+" entered scientific literal evaluated correctly");
            Calc precedence=new Calc(model,natural);
            precedence.press("6","÷","2","(","1","+","2",")",execute);
            check(!precedence.failed()&&Math.abs(precedence.value()-1)<1e-10,
                model+" MathI="+natural+" implicit multiplication outranks division expr="+precedence.expression()+" codepoints="+precedence.expression().codePoints().boxed().toList()+" value="+precedence.value()+" failed="+precedence.failed()+" output="+precedence.output());
            Calc factorial=new Calc(model,natural);
            factorial.press("5","x!",execute);
            check(!factorial.failed()&&Math.abs(factorial.value()-120)<1e-10,
                model+" MathI="+natural+" factorial unaffected");
        }
        System.out.println("PASS: "+assertions+" v4.4 production key-dispatch MathI/LineI assertions");
    }
}
