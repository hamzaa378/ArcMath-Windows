import com.novacalc.app.math.*;
import java.util.*;

/** EXP is a source token; its LCD glyph is a base-ten superscript. */
public final class V413ScientificLayoutTest {
    static int checks;
    static void ok(boolean b,String detail){checks++;if(!b)throw new AssertionError(detail);}
    static String glyphs(NaturalMathLayout.Plan p){
        StringBuilder s=new StringBuilder();
        for(NaturalMathLayout.Glyph g:p.glyphs)s.append(g.text);
        return s.toString();
    }
    public static void main(String[] args){
        for(String literal:new String[]{"1E-3","1.25E+4","7E3+2","2E","0.5E-12","sqrt(1E-6)"}){
            for(int caret=0;caret<=literal.length();caret++){
                NaturalMathLayout.Plan p=NaturalMathLayout.layout(literal,caret,23f);
                String g=glyphs(p);
                ok(p.width>0&&Float.isFinite(p.width),"geometry "+literal+" at "+caret);
                ok(g.contains("×")&&g.contains("10"),"scientific glyph "+literal+" at "+caret+" = "+g);
                ok(!g.contains("E"),"no raw EXP marker "+literal+" at "+caret+" = "+g);
                final int sourceCaret=caret;
                if(!literal.startsWith("sqrt(") || (sourceCaret>literal.indexOf('(') && sourceCaret<literal.length())) {
                    ok(p.stops.stream().anyMatch(t->t.sourceOffset==sourceCaret),"source caret still has a touch target "+literal+" at "+caret);
                }
            }
        }
        for(String expression:new String[]{"1E-3","1.25E+4","7E3+2","0.5E-12","sqrt(1E-6)","10^(3)","exp(1)"}){
            double actual=MathIOEvaluator.eval(MathIODocument.parse(expression),Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap()).re;
            double reference=Expression.eval(expression,Expression.Angle.DEG,Collections.emptyMap()).re;
            ok(Math.abs(actual-reference)<1e-9*Math.max(1,Math.abs(reference)),"AST numeric check "+expression);
        }
        System.out.println("PASS: "+checks+" v4.13 scientific LCD geometry and AST numeric checks");
    }
}
