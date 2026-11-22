import com.novacalc.app.math.*;
import java.util.*;

/** Regression gates for tree-owned EXP atoms, bounded structural edits,
 * physical precedence and proved (not guessed) fraction output. */
public final class V44AstNumericParityTest {
    private static int checks=0;
    private static void yes(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static double direct(String source){
        MathIOEvaluator.Result r=MathIOEvaluator.calculate(MathIODocument.parse(source),Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap());
        yes(r.direct,"Expected direct AST evaluation: "+source);
        return r.value.re;
    }
    private static void nearly(double actual,double expected,String message){
        yes(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-9*Math.max(1,Math.abs(expected)),
            message+" expected "+expected+" got "+actual);
    }
    private static void parity(String expression){
        double ast=direct(expression);
        double line=Expression.eval(NaturalMathEditor.completeForEvaluation(expression),
                    Expression.Angle.DEG).re;
        nearly(ast,line,"MathI/LineI precedence: "+expression);
    }
    private static String exact(String expression,boolean mixed){
        MathIODocument doc=MathIODocument.parse(expression);
        return SymbolicMath.format(doc,Expression.Angle.DEG,direct(expression),mixed);
    }
    public static void main(String[] ignored){
        for(String input:new String[]{"1E-3","1E+3","1.25E-2","7E-4+2E-4",
            "6/2(1+2)","12/3(2+2)","-2^2","(-2)^2","sin(30)^2+cos(30)^2",
            "(1+sqrt(9))^2","3nCr2","5nPr2","(2+3)(5-1)","logab(2,8)",
            "nroot(3,-8)","sqrt(2)*sqrt(8)","1.2E+3/3(2+2)"}) parity(input);
        nearly(direct("6/2(1+2)"),1,"Casio implicit multiplication priority");
        nearly(direct("1E-3+0.5"),.501,"Signed scientific exponent");
        nearly(direct("1.2E+3"),1200,"Scientific positive exponent");
        yes("3/1000".equals(exact("1E-3+2E-3",false)),"Exact exponent literals are rational");
        yes("−3 1/4".equals(exact("-13/4",true)),"Mixed fraction remains exact");
        yes(exact("1000+1/999999",true)==null,"Oversized mixed fraction falls back to decimal");
        MathIODocument atom=MathIODocument.parse("1E-3");
        MathIODocument.Range previous=atom.previousAtom(4);
        yes(previous.from==0&&previous.to==4,"EXP coefficient is a single previous AST atom");
        MathIODocument.Range selected=atom.selectAtom(2);
        yes(selected.from==0&&selected.to==4,"Touch selection includes signed EXP exponent");
        MathIOEditingSession streamed=new MathIOEditingSession();
        for(String key:new String[]{"1","E","-","3"})streamed.insert(key);
        yes("1E-3".equals(streamed.source()),"Scientific EXP built in four edits");
        nearly(MathIOEvaluator.eval(streamed.document(),Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re,.001,"Streamed scientific literal");
        yes(streamed.undo(),"EXP digit undo");
        yes("1E-".equals(streamed.source()),"Partial EXP sign retained as a numeric atom");
        yes(streamed.redo()&&"1E-3".equals(streamed.source()),"EXP digit redo");
        streamed.wrapPreviousTemplate(MathTemplateTree.Kind.ROOT);
        yes(streamed.source().equals("sqrt(1E-3)"),"INS captures the complete EXP atom");
        nearly(MathIOEvaluator.eval(streamed.document(),Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re,Math.sqrt(.001),"EXP inside root");
        MathIOEditingSession limit=new MathIOEditingSession();
        String longDigits="9".repeat(MathIODocument.MAX_SOURCE_UNITS-2);
        limit.insert(longDigits);
        int history=limit.undoDepth();
        try{limit.fraction();throw new AssertionError("Whole-template edit bypassed input limit");}
        catch(IllegalArgumentException expected){yes(expected.getMessage().contains("exceeds"),"Limit error message");}
        yes(limit.source().equals(longDigits)&&limit.undoDepth()==history,
            "Rejected fraction keeps source and undo history unchanged");
        try{limit.wrapPrevious("sqrt");throw new AssertionError("Function wrap bypassed input limit");}
        catch(IllegalArgumentException expected){yes(expected.getMessage().contains("exceeds"),"Function limit");}
        yes(limit.source().equals(longDigits),"Rejected function wrap is atomic");
        Random random=new Random(443);
        for(int i=0;i<500;i++){
            int a=1+random.nextInt(100),b=1+random.nextInt(40),c=1+random.nextInt(15);
            parity(a+"/"+b+"("+c+"+2)");
            parity(a+"E-2+"+b);
        }
        System.out.println("PASS: "+checks+" v4.4 AST/scientific/precedence/limit assertions");
    }
}
