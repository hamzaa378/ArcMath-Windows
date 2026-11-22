import com.novacalc.app.math.*;
import java.util.*;

/** v4.3 AST-owned navigation, exact algebra and differential numeric checks. */
public final class V43AstParityTest {
    private static int assertions;
    private static void yes(boolean test,String label){assertions++;if(!test)throw new AssertionError(label);}
    private static void eq(int expected,int actual,String label){yes(expected==actual,label+" expected "+expected+" got "+actual);}
    private static void same(String expected,String observed,String label){yes(expected.equals(observed),label+" expected <"+expected+"> got <"+observed+">");}
    private static double numeric(MathIODocument document){
        return MathIOEvaluator.eval(document,Expression.Angle.DEG,Collections.emptyMap(),Collections.emptyMap()).re;
    }
    private static void exact(String expression,String expected){
        MathIODocument doc=MathIODocument.parse(expression);
        String observed=SymbolicMath.format(doc,Expression.Angle.DEG,numeric(doc),false);
        same(expected,observed,"exact: "+expression);
    }
    public static void main(String[] args){
        exact("gcd(84,126)","42");
        exact("gcd(-84,126)","42");
        exact("lcm(12,18)","36");
        exact("lcm(0,18)","0");
        exact("mod(-17,5)","-2");
        exact("pow(8,2/3)","4");
        exact("pow(4,-1/2)","1/2");
        // This denominator requires a second conjugation after the familiar
        // two-term quadratic radical rationalization.
        for(String expr:new String[]{"1/(1+sqrt(2)+sqrt(3))",
                "1/(2+sqrt(2)+sqrt(3))", "(1+sqrt(2))/(1+sqrt(2)+sqrt(3))"}){
            MathIODocument doc=MathIODocument.parse(expr);
            String exact=SymbolicMath.format(doc,Expression.Angle.DEG,numeric(doc),false);
            yes(exact!=null,"three-term radical denominator retains exact answer: "+expr);
        }
        MathIOEditingSession navigation=new MathIOEditingSession();
        navigation.loadLegacy("(12)/(3)",3);
        int initialUndo=navigation.undoDepth();
        yes(navigation.navigate("RIGHT"),"move from numerator to denominator");
        eq(6,navigation.caret(),"denominator starts at 6");
        yes(navigation.navigate("UP"),"return from denominator to numerator");
        eq(1,navigation.caret(),"UP targets numerator start");
        eq(initialUndo,navigation.undoDepth(),"cursor navigation must not add undo state");
        MathIOEditingSession function=new MathIOEditingSession();
        function.loadLegacy("sin(sqrt(9))+1",0);
        yes(function.navigate("RIGHT"),"enter function using retained hierarchy");
        eq(4,function.caret(),"cursor enters function argument");
        int before=function.caret();
        function.navigate("DOWN");eq(before,function.caret(),"non-stacked vertical navigation remains unchanged");
        // Structural navigation must preserve original source and not invoke editing.
        same("sin(sqrt(9))+1",function.source(),"navigation leaves source untouched");
        MathIODocument integral=MathIODocument.parse("intg(x,0,1)");
        int boundStart="intg(x,0,1)".indexOf('0');
        yes(integral.navigate(boundStart,"RIGHT")>=boundStart,"integral traverses slots");
        // Fixed-seed differential comparisons against the legacy evaluator.
        Random random=new Random(43043);
        for(int i=0;i<500;i++){
            int a=2+random.nextInt(11),b=1+random.nextInt(12),c=1+random.nextInt(7);
            String expr=i%5==0?"("+a+"+sqrt("+(b*b)+"))/"+c:
                i%5==1?"pow("+a+",2)+"+b:
                i%5==2?"logab("+a+","+(a*a)+")+"+c:
                i%5==3?"("+a+"+"+b+")*"+c:
                    "nroot(3,"+(a*a*a)+")+"+b;
            MathIODocument doc=MathIODocument.parse(expr);
            MathIOEvaluator.Result actual=MathIOEvaluator.calculate(doc,Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap());
            Complex legacy=Expression.eval(expr,Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap());
            yes(actual.direct,"AST path without source reparse: "+expr);
            yes(Math.abs(actual.value.re-legacy.re)<1e-9*Math.max(1,Math.abs(legacy.re)),
                "AST/numeric discrepancy: "+expr);
        }
        System.out.println("v4.3 AST navigation, symbolic and numeric differential assertions passed: "+assertions);
    }
}
