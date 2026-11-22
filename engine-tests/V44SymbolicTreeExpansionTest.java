import com.novacalc.app.math.*;
import java.util.*;
/** Source-level acceptance for exact real-algebraic sign decisions and direct
 * AST template construction. Never infer exact answers from rounded doubles. */
public final class V44SymbolicTreeExpansionTest {
    private static int count;
    static void ok(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
    static String exact(String source){
        MathIODocument doc=MathIODocument.parse(source);
        MathIOEvaluator.Result numeric=MathIOEvaluator.calculate(doc,Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap());
        ok(numeric.direct,"AST fallback: "+source);
        return SymbolicMath.format(doc,Expression.Angle.DEG,numeric.value.re,false);
    }
    static void symbol(String input,String expected){
        String out=exact(input);
        ok(expected.equals(out),input+" -> "+out+" (expected "+expected+")");
    }
    static void tree(MathIOEditingSession edit, String expected, MathTemplateTree.Kind kind){
        ok(expected.equals(edit.source()),"Source "+edit.source()+" vs "+expected);
        ok(edit.document().serialize().equals(expected),"Tree serialization round trip");
        ok(edit.document().root().depth()>=2,"Nested AST required");
        boolean found=false;
        for(MathTemplateTree.Template node:MathTemplateTree.parse(expected).templates())
            if(node.kind==kind)found=true;
        ok(found,"AST template should create navigation slots: "+kind);
    }
    public static void main(String[] ignored){
        symbol("abs(1-sqrt(2))","−1+√2");
        symbol("abs(sqrt(2)-3)","3−√2");
        symbol("abs(sqrt(2)-sqrt(2))","0");
        symbol("abs(3-2*sqrt(2))","3−2√2");
        symbol("floor(sqrt(2))","1");
        symbol("ceil(sqrt(2))","2");
        symbol("trunc(-sqrt(2))","-1");
        symbol("floor(-sqrt(2))","-2");
        symbol("frac(-sqrt(2))","2−√2");
        symbol("sign(sqrt(2)-3)","-1");
        symbol("sign(sqrt(2)-1)","1");
        symbol("min(sqrt(2),sqrt(3))","√2");
        symbol("max(sqrt(2),sqrt(3))","√3");
        symbol("round(sqrt(2))","1");
        symbol("round(sqrt(3))","2");
        symbol("1/(sqrt(2)+sqrt(3))","−√2+√3");
        ok(exact("sign(sqrt(2)-1.4142135623730951)")==null,
            "Numeric/analytic disagreement must suppress exact sign claims");
        MathIOEditingSession s=new MathIOEditingSession();
        s.integral();tree(s,"intg(,,)",MathTemplateTree.Kind.INTEGRAL);
        ok(s.caret()==5,"Integral enters the function field");
        ok(s.undo()&&s.source().isEmpty(),"Integral structural undo");
        s.derivative();tree(s,"diff(,)",MathTemplateTree.Kind.DERIVATIVE);
        ok(s.undo()&&s.source().isEmpty(),"Derivative structural undo");
        s.summation();tree(s,"sigma(,,)",MathTemplateTree.Kind.SUMMATION);
        ok(s.undo()&&s.source().isEmpty(),"Summation structural undo");
        s.tenPower();tree(s,"10^()",MathTemplateTree.Kind.POWER);
        ok(s.caret()==4,"Ten-power caret in the exponent");
        ok(s.undo()&&s.source().isEmpty(),"10-power undo");
        s.insert("2");s.power();tree(s,"2^()",MathTemplateTree.Kind.POWER);
        ok(s.caret()==3,"Power caret in exponent");
        s.insert("3");ok(s.source().equals("2^(3)"),"AST edits exponent slot");
        ok(Math.abs(MathIOEvaluator.eval(s.document(),Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re-8)<1e-12,"AST exponent evaluates");
        ok(s.undo()&&s.source().equals("2^()"),"Exponent undo");
        s=new MathIOEditingSession();s.fixedPower(2);tree(s,"^(2)",MathTemplateTree.Kind.POWER);
        ok(s.undo()&&s.source().isEmpty(),"Fixed exponent source owned by AST");
        s.power();tree(s,"()^()",MathTemplateTree.Kind.POWER);
        ok(s.caret()==1,"Blank-base caret positioned in first slot");
        s.insert("4");ok(s.source().equals("(4)^()"),"Blank-base slot editable");
        ok(s.document().serialize().equals(MathIODocument.parse(s.source()).serialize()),"Round trip without loss");
        // A regression in earlier AST editing appended new input after an
        // incomplete group, leaving a dangling GROUP node at evaluation.
        // These checks require incremental source input to remain tree-owned.
        MathIOEditingSession nested=new MathIOEditingSession();
        for(String token:new String[]{"6","÷","2","(","1","+","2"})nested.insert(token);
        ok(nested.document().root().children.size()==4,"Incremental group is one owned node");
        ok(nested.document().root().children.get(3).type==MathIODocument.Type.GROUP,
           "Open group contains all typed child operators");
        nested.closeTemplate();
        ok(nested.source().equals("6÷2(1+2)"),"Closing parenthesis modifies group punctuation");
        ok(nested.document().root().children.get(3).children.get(0).serialize().equals("1+2"),
           "Closed group retains its AST argument");
        ok(Math.abs(MathIOEvaluator.eval(nested.document(),Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re-1)<1e-12,
           "Direct AST evaluation after key-by-key parenthesis entry");
        nested.insert("×");nested.insert("2");
        ok(Math.abs(MathIOEvaluator.eval(nested.document(),Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re-2)<1e-12,
           "Text entered after group closing belongs outside the group");
        MathIOEditingSession openFunction=new MathIOEditingSession();
        openFunction.insert("sqrt(");openFunction.insert("9");openFunction.closeTemplate();
        ok(openFunction.source().equals("sqrt(9)"),"Incomplete named function closes structurally");
        ok(Math.abs(MathIOEvaluator.eval(openFunction.document(),Expression.Angle.DEG,
            Collections.emptyMap(),Collections.emptyMap()).re-3)<1e-12,
           "Direct AST evaluation of incrementally entered function");
        System.out.println("PASS: "+count+" v4.4 algebraic-sign and owned-template assertions");
    }
}
