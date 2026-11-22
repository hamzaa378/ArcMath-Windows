import com.novacalc.app.math.*;
import java.util.*;

/** One scalar expression tree for LineIO and MathIO, with no parser fallback. */
public final class V45UnifiedAstTest {
    static int checks;
    static void verify(boolean good,String message){
        checks++;
        if(!good)throw new AssertionError(message);
    }
    static void close(String label,double actual,double expected){
        verify(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-8*Math.max(1,Math.abs(expected)),
            label+": "+actual+" expected "+expected);
    }
    static Complex ast(String s,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> defs){
        MathIOEvaluator.Result r=MathIOEvaluator.calculate(MathIODocument.parse(s),angle,vars,defs);
        verify(r.direct,"No fallback for AST-supported expression "+s);
        return r.value;
    }
    static void bad(String label,Runnable invoke){
        boolean thrown=false;
        try{invoke.run();}catch(IllegalArgumentException|ArithmeticException expected){thrown=true;}
        verify(thrown,label+" should reject unsupported or invalid source");
    }
    public static void main(String[] ignored){
        Map<String,Complex> memory=new HashMap<>();memory.put("x",Complex.real(2));
        memory.put("e",Complex.real(11));
        Map<String,String> defs=new HashMap<>();defs.put("f","x^2+1");defs.put("g","f(x)+2");
        String[] entries={
            "6÷2(1+2)","2(3+4)","1E-3+2E-3","sqrt(2)*sqrt(8)",
            "(3)/(4)","mixed(2,1,3)","logab(2,8)","nroot(3,-8)",
            "5nPr2","5nCr2","sin(30)^2+cos(30)^2","-2^2",
            "(2+3)(4-1)","x^3","f(3)+g(2)","intg(x^2,0,3)",
            "diff(x^3,2)","sigma(x,1,10)","e+1","2π"
        };
        for(String s:entries)for(Expression.Angle angle:Expression.Angle.values()){
            double fromAst=ast(s,angle,memory,defs).re;
            double fromString=Expression.eval(s,angle,memory,defs).re;
            close("Single grammar for "+s+" in "+angle,fromString,fromAst);
        }
        close("Casio implicit multiplication precedence",ast("6÷2(1+2)",Expression.Angle.DEG,memory,defs).re,1);
        close("Native calculus tree",ast("diff(x^3,2)",Expression.Angle.DEG,memory,defs).re,12);
        close("Native 3-field mixed number",ast("mixed(2,1,3)",Expression.Angle.DEG,memory,defs).re,7d/3);
        close("Native function AST",ast("g(3)",Expression.Angle.DEG,memory,defs).re,12);
        // Key-by-key MathIO keeps its editable, incompletely closed group.
        MathIOEditingSession editing=new MathIOEditingSession();
        for(String key:new String[]{"sin(","3","0"})editing.insert(key);
        verify(editing.source().equals("sin(30"),"No fake closing punctuation inserted");
        close("Incremental AST virtual group closure",MathIOEvaluator.eval(editing.document(),
            Expression.Angle.DEG,memory,defs).re,.5);
        bad("LineIO requires a closing parenthesis",()->Expression.eval("sin(30",Expression.Angle.DEG));
        bad("Unsupported unary glyph is rejected explicitly",()->Expression.eval("2&3",Expression.Angle.DEG));
        bad("Unknown identifier",()->Expression.eval("missing",Expression.Angle.DEG));
        bad("Unknown function",()->Expression.eval("unknown(3)",Expression.Angle.DEG));
        bad("No recovered fallback for malformed token",()->MathIOEvaluator.eval(
            MathIODocument.parse("4@2"),Expression.Angle.DEG,memory,defs));
        bad("Incomplete empty fraction",()->MathIOEvaluator.eval(MathIODocument.parse("(2)/()"),
            Expression.Angle.DEG,memory,defs));
        Complex[] chain=Expression.evalStatements("3+2:ans*4:f(ans)",Expression.Angle.DEG,memory,defs);
        verify(chain.length==3,"Three statement results retained");
        close("Chained ANS result 1",chain[0].re,5);
        close("Chained ANS result 2",chain[1].re,20);
        close("Chained registered function",chain[2].re,401);
        verify(!memory.containsKey("ans"),"ANS statement chain does not modify external registers");
        Complex[] nested=Expression.evalStatements("max(2,3):g(ans)",Expression.Angle.DEG,memory,defs);
        close("Nested comma isn't separator",nested[0].re,3);
        close("FUNCTION uses carried ANS",nested[1].re,12);
        bad("Empty statement",()->Expression.evalStatements("2::3",Expression.Angle.DEG,memory,defs));
        bad("Unbalanced statement",()->Expression.evalStatements("2:(3+4",Expression.Angle.DEG,memory,defs));
        verify("Syntax ERROR".equals(MathIOErrorMap.classify(new IllegalArgumentException(
            "Unsupported expression syntax"),true,"CALCULATE")),"Unsupported lexical syntax displays Syntax ERROR");
        System.out.println("PASS: "+checks+" v4.5 single AST grammar, calculus, functions and error checks");
    }
}
