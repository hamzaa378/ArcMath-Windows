import com.novacalc.app.math.*;
import java.util.Collections;
import java.util.Random;

/** Focused v4.2 structural-editor and algebraic exactness acceptance tests. */
public final class V42AstSymbolicParityTest {
    private static int checks;
    private static void yes(boolean value,String note){checks++;if(!value)throw new AssertionError(note);}
    private static void eq(String expected,String actual,String note){
        yes(expected.equals(actual),note+" expected <"+expected+"> observed <"+actual+">");
    }
    private static void exact(String input,String expected){
        MathIODocument doc=MathIODocument.parse(input);
        MathIOEvaluator.Result answer=MathIOEvaluator.calculate(doc,Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap());
        String symbolic=SymbolicMath.format(doc,Expression.Angle.DEG,answer.value.re,false);
        eq(expected,symbolic,"AST exact "+input);
    }
    private static void exactMode(String input,Expression.Angle mode,String expected){
        MathIODocument doc=MathIODocument.parse(input);
        double result=MathIOEvaluator.eval(doc,mode,Collections.emptyMap(),Collections.emptyMap()).re;
        eq(expected,SymbolicMath.format(doc,mode,result,false),"AST angle-mode exact "+input);
    }
    public static void main(String[] args){
        MathIOEditingSession session=new MathIOEditingSession();
        session.insert("1");session.insert("2");session.insert("3");
        eq("123",session.source(),"numeric node coalescing");
        session.wrapPrevious("sqrt");eq("sqrt(123)",session.source(),"INS uses retained AST");
        yes(session.undo(),"INS undo");eq("123",session.source(),"undo restores number");
        session.placeCaret(3);session.fixedPower(2);eq("123^(2)",session.source(),"square template");
        yes(session.undo(),"fixed exponent undo");eq("123",session.source(),"undo square");
        MathIOEditingSession integral=new MathIOEditingSession();
        integral.integral();eq("intg(,,)",integral.source(),"integral structural insertion");
        integral.insert("x");eq("intg(x,,)",integral.source(),"integral slot editing");
        MathIOEditingSession derivative=new MathIOEditingSession();derivative.derivative();
        eq("diff(,)",derivative.source(),"derivative structural insertion");
        MathIOEditingSession sigma=new MathIOEditingSession();sigma.summation();
        eq("sigma(,,)",sigma.source(),"summation structural insertion");
        MathIOEditingSession closing=new MathIOEditingSession();closing.insertTemplate("sqrt()",5);
        closing.insert("9");closing.closeTemplate();
        eq("sqrt(9)",closing.source(),"close template without new punctuation");
        yes(closing.caret()==7,"caret moved out of root");
        closing.insert("+1");eq("sqrt(9)+1",closing.source(),"subsequent input after closing");
        // Calculated answers are checked against the AST tree, not a guessed
        // symbolic interpretation of an approximate double.
        exact("sqrt(3+2sqrt(2))","1+√2");
        exact("sqrt(5+2sqrt(6))","√2+√3");
        exact("1/(sqrt(2)+sqrt(3))","−√2+√3");
        exact("4^(1/2)","2");
        exact("8^(2/3)","4");
        exact("4^(-1/2)","1/2");
        exact("nroot(3,125/8)","5/2");
        exact("logab(4,2)","1/2");
        exact("logab(8,4)","2/3");
        exact("logab(1/2,8)","-3");
        exact("abs(-sqrt(8))","2√2");
        exact("ln(1)","0");
        exact("exp(0)","1");
        exact("6nCr2","15");
        exact("8nPr2","56");
        exact("5!","120");
        exact("50%","1/2");
        exact("logab(6,36)","2");
        exact("logab(36,6)","1/2");
        exact("0.1+0.2","3/10");
        exact("sqrt(2)+sqrt(2)","2√2");
        exact("log(100)","2");
        exact("logtwo(8)","3");
        exact("asin(1/2)","30");
        exact("asin(-1)","-90");
        exact("acos(1/2)","60");
        exact("atan(1)","45");
        exactMode("atan(1)",Expression.Angle.RAD,"π/4");
        exactMode("asin(1/2)",Expression.Angle.RAD,"π/6");
        exactMode("acos(1/2)",Expression.Angle.GRAD,"200/3");
        exact("floor(-1.2)","-2");
        exact("ceil(-1.2)","-1");
        exact("frac(-1.2)","4/5");
        exact("round(2.6)","3");
        exact("sign(-42)","-1");
        exact("min(2,3)","2");
        exact("max(2,3)","3");
        exact("nroot(3,-8)","-2");
        // No invented exact formula for unsupported irrational inputs.
        MathIODocument unsupported=MathIODocument.parse("sin(13)");
        double numeric=MathIOEvaluator.eval(unsupported,Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re;
        yes(SymbolicMath.format(unsupported,Expression.Angle.DEG,numeric,false)==null,
            "unsupported sine cannot be guessed from a floating-point approximation");
        Random rand=new Random(42014);
        for(int i=0;i<400;i++){
            int a=rand.nextInt(30)+1,b=rand.nextInt(30)+1;
            MathIODocument doc=MathIODocument.parse(a+"/"+b+"+"+b+"/"+a);
            double numericResult=MathIOEvaluator.eval(doc,Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap()).re;
            String symbol=SymbolicMath.format(doc,Expression.Angle.DEG,numericResult,false);
            yes(symbol!=null,"random rational stays exact #"+i);
            yes(!symbol.contains("NaN"),"random exact result finite #"+i);
        }
        System.out.println("v4.2 AST/symbolic assertions passed: "+checks);
    }
}
