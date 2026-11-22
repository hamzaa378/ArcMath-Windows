import com.novacalc.app.math.*;
import java.util.*;

/** v4.1 follow-up: nested ordinary syntax must remain AST-owned and selected
 * mathematical template keys must splice child nodes, not text slices. */
public final class V41AstNestedEditorTest {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(double want,double actual,String description){
        check(Double.isFinite(actual)&&Math.abs(want-actual)<=1e-8*Math.max(1,Math.abs(want)),
            description+" expected "+want+" actual "+actual);
    }
    private static double direct(String source,Map<String,String> definitions){
        MathIODocument doc=MathIODocument.parse(source);
        check(source.equals(doc.serialize()),"AST lossless serialization: "+source);
        MathIOEvaluator.Result value=MathIOEvaluator.calculate(doc,Expression.Angle.DEG,
            Collections.emptyMap(),definitions);
        check(value.direct,"Unexpected serialized-expression evaluation fallback: "+source);
        return value.value.re;
    }
    private static MathIOEditingSession wrap(String source,MathTemplateTree.Kind kind){
        MathIOEditingSession edit=new MathIOEditingSession();
        edit.loadLegacy(source,source.length());edit.select(0,source.length());
        edit.commit(edit.document().wrapTemplate(edit.selection(),kind));
        return edit;
    }
    public static void main(String[] args){
        Map<String,String> functions=new HashMap<>();functions.put("f","x+2");
        near(8,direct("2*(sqrt(9)+1)",functions),"root nested in ordinary grouping");
        near(6,direct("f(sqrt(9))+1",functions),"root nested in registered function");
        near(3.5,direct("(sqrt(16)+sqrt(9))/(2)",functions),"root nested in fraction-like grouping");
        near(5,direct("sqrt((2+3)^2)",functions),"power nested in root argument");
        near(3,direct("logab(2,sqrt(16)+4)",functions),"root nested in base-log argument");
        near(1,direct("sin(sqrt(9)*30)",functions),"trig nested root");
        near(2,direct("f(sqrt(9)-3)",functions),"registered function of nested root");
        near(3,direct("((sqrt(9)))",functions),"nested ordinary groups own nested template");
        MathIOEditingSession insideGroup=new MathIOEditingSession();
        insideGroup.loadLegacy("2*(sqrt(9)+1)",13);
        insideGroup.select(3,10);
        insideGroup.insert("sqrt(16)");
        check("2*(sqrt(16)+1)".equals(insideGroup.source()),
            "replacing nested root preserves enclosing ordinary parentheses");
        near(10,direct(insideGroup.source(),functions),"edited nested AST evaluation");
        check(insideGroup.undo(),"nested AST edit undo available");
        check("2*(sqrt(9)+1)".equals(insideGroup.source()),"nested AST edit undo restores prior tree");
        insideGroup.select(1,5);
        MathIODocument.Range crossing=insideGroup.selection();
        check(crossing.from==1&&crossing.to==13,
            "drag selection across protected parenthesis expands to complete group");
        MathIOEditingSession root=wrap("9",MathTemplateTree.Kind.ROOT);
        check("sqrt(9)".equals(root.source()),"root wraps AST child");
        check(root.undo()&&"9".equals(root.source()),"undo restores original subtree");
        check(root.redo()&&"sqrt(9)".equals(root.source()),"redo restores wrapped subtree");
        MathIOEditingSession power=wrap("9",MathTemplateTree.Kind.POWER);
        check("(9)^()".equals(power.source()),"power owns base and exponent separately");
        power.insert("2");check("(9)^(2)".equals(power.source()),"typing targets exponent slot");
        near(81,direct(power.source(),functions),"power AST evaluate");
        MathIOEditingSession frac=wrap("9",MathTemplateTree.Kind.FRACTION);
        check("(9)/()".equals(frac.source()),"fraction owns numerator and denominator");
        frac.insert("3");check("(9)/(3)".equals(frac.source()),"typing targets denominator slot");
        near(3,direct(frac.source(),functions),"fraction AST evaluate");
        MathIOEditingSession log=wrap("8",MathTemplateTree.Kind.LOG_BASE);
        check("logab(,8)".equals(log.source()),"log owns base and argument separately");
        log.insert("2");check("logab(2,8)".equals(log.source()),"typing targets base slot");
        near(3,direct(log.source(),functions),"base-log AST evaluate");
        MathIOEditingSession nroot=wrap("8",MathTemplateTree.Kind.INDEXED_ROOT);
        check("nroot(,8)".equals(nroot.source()),"indexed root owns degree and radicand");
        nroot.insert("3");check("nroot(3,8)".equals(nroot.source()),"typing targets index slot");
        near(2,direct(nroot.source(),functions),"indexed root AST evaluate");
        Random random=new Random(410041);
        for(int i=0;i<450;i++){
            int a=random.nextInt(81)+1,b=random.nextInt(40)+1;
            String source="2*(sqrt("+a+")+"+b+")";
            near(2*(Math.sqrt(a)+b),direct(source,functions),"random parent-root AST case "+i);
        }
        System.out.println("PASS: "+checks+" v4.1 nested AST / template ownership assertions");
    }
}
