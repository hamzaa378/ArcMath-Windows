import com.novacalc.app.math.*;
import java.util.*;

/** v4.1 focused structural-ownership and conservative exactness regression. */
public final class V41AstAndSymbolicTest {
    private static int checks=0;
    private static void require(boolean yes,String description){
        checks++;if(!yes)throw new AssertionError(description);
    }
    private static void eq(String expected,String actual,String description){
        require(expected.equals(actual),description+" expected="+expected+" actual="+actual);
    }
    private static void close(double expected,double actual,double tolerance,String description){
        require(Math.abs(expected-actual)<=tolerance,description+" expected="+expected+" actual="+actual);
    }
    private static void exact(String source,Expression.Angle angle,String expected){
        double numeric=MathIOEvaluator.eval(MathIODocument.parse(source),angle,Collections.emptyMap(),Collections.emptyMap()).re;
        eq(expected,SymbolicMath.format(source,angle,numeric,false),"exact "+source);
        eq(expected,SymbolicMath.format(MathIODocument.parse(source),angle,numeric,false),"AST exact "+source);
    }
    private static void check(){
        MathIOEditingSession edit=new MathIOEditingSession();
        edit.insertTemplate("sqrt()",5);
        eq("sqrt()",edit.source(),"AST insertion created function");
        require(edit.caret()==5,"caret begins inside root");
        edit.insert("9");
        eq("sqrt(9)",edit.source(),"AST typing in root");
        require(edit.undo(),"structural undo available");
        eq("sqrt()",edit.source(),"undo preserved structural root");
        require(edit.redo(),"structural redo available");
        eq("sqrt(9)",edit.source(),"redo restored root");
        edit.placeCaret(5);
        edit.select(5,6);
        edit.wrap("sin");
        eq("sqrt(sin(9))",edit.source(),"AST wraps selected root argument");
        edit.undo();
        eq("sqrt(9)",edit.source(),"undo restores AST child");
        edit.select(0,edit.source().length());
        edit.deleteSelection();
        eq("",edit.source(),"structural delete whole template");
        edit.undo();
        eq("sqrt(9)",edit.source(),"restore whole tree");
        edit.placeCaret(edit.source().length());
        edit.backspace();
        eq("",edit.source(),"atomic DEL on closing root delimiter");
        MathIOEditingSession nested=new MathIOEditingSession();
        nested.loadLegacy("(7)/(6)+logab(2,8)",0);
        nested.select(1,2);
        nested.insert("3");
        eq("(3)/(6)+logab(2,8)",nested.source(),"direct slot replacement");
        nested.select(0,7);
        nested.wrap("sqrt");
        eq("sqrt((3)/(6))+logab(2,8)",nested.source(),"direct AST whole-fraction move");
        MathIOEvaluator.Result ast=MathIOEvaluator.calculate(MathIODocument.parse("sqrt((4)/(9))+sin(30)"),
            Expression.Angle.DEG,Collections.emptyMap(),Collections.emptyMap());
        require(ast.direct,"expression calculates from AST");
        close(7d/6,ast.value.re,1e-9,"fraction trig AST");
        Map<String,String> defs=new HashMap<>();defs.put("f","x^2+1");defs.put("g","f(x)+2");
        MathIOEvaluator.Result composed=MathIOEvaluator.calculate(MathIODocument.parse("g(3)"),
            Expression.Angle.DEG,Collections.emptyMap(),defs);
        require(composed.direct,"nested named functions AST direct");
        close(12,composed.value.re,1e-9,"f-g composition");
        for(String source:new String[]{"intg(x^2,0,1)","diff(x^3,2)","sigma(x^2,1,10)"}){
            MathIOEvaluator.Result r=MathIOEvaluator.calculate(MathIODocument.parse(source),
                Expression.Angle.DEG,Collections.emptyMap(),Collections.emptyMap());
            require(r.direct,"calculus AST direct "+source);
            double expect=source.startsWith("intg")?1d/3:source.startsWith("diff")?12:385;
            close(expect,r.value.re,source.startsWith("diff")?1e-5:1e-8,"AST calculus "+source);
        }
        exact("0.125+0.375",Expression.Angle.DEG,"1/2");
        exact("sqrt(2)*sqrt(8)",Expression.Angle.DEG,"4");
        exact("1/(1+sqrt(2))",Expression.Angle.DEG,"−1+√2");
        exact("sin(15)",Expression.Angle.DEG,"−√2/4+√6/4");
        exact("cos(75)",Expression.Angle.DEG,"−√2/4+√6/4");
        exact("tan(15)",Expression.Angle.DEG,"2−√3");
        exact("logab(2,1/8)",Expression.Angle.DEG,"-3");
        exact("cbrt(8/27)",Expression.Angle.DEG,"2/3");
        exact("nroot(2,1/2)",Expression.Angle.DEG,"√2/2");
        exact("π/3+π/6",Expression.Angle.RAD,"π/2");
        java.util.Random random=new java.util.Random(41821);
        for(int k=0;k<1800;k++){
            int a=random.nextInt(1000),b=random.nextInt(1000);
            MathIOEditingSession seq=new MathIOEditingSession();
            for(char digit:Integer.toString(a).toCharArray())seq.insert(String.valueOf(digit));
            seq.insert("+");
            for(char digit:Integer.toString(b).toCharArray())seq.insert(String.valueOf(digit));
            eq(a+"+"+b,seq.source(),"keypress-digit coalescing #"+k);
            MathIOEvaluator.Result direct=MathIOEvaluator.calculate(seq.document(),Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap());
            require(direct.direct,"keypress document directly evaluable #"+k);
            close(a+b,direct.value.re,1e-8,"AST arithmetic after individual keypresses #"+k);
            MathIOEvaluator.Result reload=MathIOEvaluator.calculate(MathIODocument.parse(seq.source()),
                Expression.Angle.DEG,Collections.emptyMap(),Collections.emptyMap());
            close(direct.value.re,reload.value.re,1e-8,"AST and persistence adapter agree #"+k);
            require(seq.undo(),"AST undo availability #"+k);
            require(seq.redo(),"AST redo availability #"+k);
            eq(a+"+"+b,seq.source(),"redo retains adjacent digit semantics #"+k);
        }
        require(SymbolicMath.format("sin(13)",Expression.Angle.DEG,Math.sin(Math.toRadians(13)),false)==null,
            "unsupported values do not get made-up exact results");
        System.out.println("v4.1 AST and exact-symbolic checks passed: "+checks);
    }
    public static void main(String[] args){check();}
}
