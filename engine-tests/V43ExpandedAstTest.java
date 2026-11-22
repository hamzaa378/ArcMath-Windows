import com.novacalc.app.math.*;
import java.util.*;

/** Incomplete-source groups stay owned by the AST with virtual closure only
 * at evaluation. Differential checks never reconstruct a source string. */
public final class V43ExpandedAstTest {
    private static int count;
    static void check(boolean condition,String description){count++;if(!condition)throw new AssertionError(description);}
    static void checkEval(String expression,double answer){
        MathIODocument doc=MathIODocument.parse(expression);
        check(expression.equals(doc.serialize()),"Unfinished source must round-trip: "+expression);
        MathIOEvaluator.Result result=MathIOEvaluator.calculate(doc,Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap());
        check(result.direct,"Incomplete group must evaluate from AST, not text fallback: "+expression);
        check(Math.abs(result.value.re-answer)<1e-8,"Wrong direct result: "+expression+" -> "+result.value);
    }
    public static void main(String[] args){
        checkEval("sin(30",0.5);
        checkEval("(1+2",3);
        checkEval("2(3+4",14);
        checkEval("pow(2,3",8);
        checkEval("sqrt(9",3);
        checkEval("logab(2,8",3);
        checkEval("(1+sqrt(9",4);
        MathIOEditingSession session=new MathIOEditingSession();
        session.loadLegacy("sin(3",5);
        session.insert("0");
        check("sin(30".equals(session.source()),"Incomplete AST function should accept further argument digits");
        checkEval(session.source(),.5);
        check(session.undo(),"Structural edit should undo in one step");
        check("sin(3".equals(session.source()),"Undo restores partially entered group exactly");
        check(session.redo(),"Partial function digit redoes in one step");
        check("sin(30".equals(session.source()),"Redo restores whole AST expression");
        // Empty arguments must continue to report an error, not be accepted as 0.
        for(String incomplete:new String[]{"sin(","pow(2,","(1+"}){
            boolean rejected=false;
            try{MathIOEvaluator.calculate(MathIODocument.parse(incomplete),Expression.Angle.DEG,
                    Collections.emptyMap(),Collections.emptyMap());}
            catch(RuntimeException ok){rejected=true;}
            check(rejected,"Truly missing operand should remain an error: "+incomplete);
        }
        System.out.println("PASS: "+count+" v4.3 incomplete-group AST assertions");
    }
}
