import com.novacalc.app.math.*;
import java.util.*;

/** Manual-grounded menu and exact-result regression contract for v3.3. */
public final class V33MathIOAndMenuTest {
    private static int assertions=0;
    static void check(boolean condition,String name){assertions++;if(!condition)throw new AssertionError(name);}
    static void eq(Object want,Object actual,String name){check(Objects.equals(want,actual),name+" expected "+want+" got "+actual);}
    static void exact(String input,Expression.Angle angle,String answer){
        double numeric=Expression.eval(input,angle).re;
        eq(answer,SymbolicMath.format(input,angle,numeric,false),"symbolic "+input);
    }
    static void editor(){
        String input="sqrt((1)/(2))+intg(x^2,0,3)";
        MathTemplateTree tree=MathTemplateTree.parse(input);
        check(tree.templates().stream().anyMatch(t->t.kind==MathTemplateTree.Kind.ROOT),"nested root parsed");
        check(tree.templates().stream().anyMatch(t->t.kind==MathTemplateTree.Kind.FRACTION),"nested fraction parsed");
        check(tree.templates().stream().anyMatch(t->t.kind==MathTemplateTree.Kind.INTEGRAL),"integral parsed");
        eq("",NaturalMathEditor.backspace("sqrt()",5).text,"delete entire empty radical");
        eq("",NaturalMathEditor.backspace("cbrt()",5).text,"delete entire empty cube root");
        eq("",NaturalMathEditor.backspace("intg(,,)",5).text,"delete empty integral");
        eq("",NaturalMathEditor.backspace("diff(,)",5).text,"delete empty derivative");
        eq("",NaturalMathEditor.backspace("sigma(,,)",6).text,"delete empty summation");
        eq("",NaturalMathEditor.backspace("()/()",1).text,"delete whole empty fraction");
        MathTemplateTree nested=MathTemplateTree.parse("sqrt((1)/(2))");
        int start=5, count=0;
        for(MathTemplateTree.Template t:nested.templates())if(t.start>=0&&t.end<=13)count++;
        check(count>=2,"nested math slots retain structure");
        eq(5,NaturalMathEditor.move("sqrt()",6,"LEFT"),"left exits empty radicand to boundary");
        NaturalMathLayout.Plan result=NaturalMathLayout.layoutResult("(sqrt(2))/(2)",24);
        check(!result.containsCaret(),"exact result never draws input cursor");
        check(result.fractionBars()>=2,"radical overbar and fraction bar both present");
        check(result.width>10&&result.bottom>result.top,"structured result geometry");
        NaturalMathEditor.Edit pow=NaturalMathEditor.power("sqrt(2)",7);
        check(pow.text.contains("^()"),"power can nest after radical");
    }
    static void symbolics(){
        exact("1/3+1/6",Expression.Angle.DEG,"1/2");
        exact("(2)/(3)+(1)/(6)",Expression.Angle.DEG,"5/6");
        exact("sqrt(8)",Expression.Angle.DEG,"2√2");
        exact("sqrt(2)+sqrt(8)",Expression.Angle.DEG,"3√2");
        exact("sqrt(1/2)",Expression.Angle.DEG,"√2/2");
        exact("sqrt(9/16)",Expression.Angle.DEG,"3/4");
        exact("π/6+π/3",Expression.Angle.RAD,"π/2");
        exact("-2π/3",Expression.Angle.RAD,"−2π/3");
        exact("sin(30)",Expression.Angle.DEG,"1/2");
        exact("cos(45)",Expression.Angle.DEG,"√2/2");
        exact("sin(π/6)",Expression.Angle.RAD,"1/2");
        exact("tan(45)",Expression.Angle.DEG,"1");
        exact("mixed(2,1,3)",Expression.Angle.DEG,"7/3");
        check(SymbolicMath.format("0.3333333",Expression.Angle.DEG,.3333333,false)==null,
            "decimal not falsely declared rational");
        check(SymbolicMath.format("sqrt(2)+π",Expression.Angle.DEG,Math.sqrt(2)+Math.PI,false)!=null,
            "sum of unrelated symbolic terms is retained without guessing");
        check(SymbolicMath.format("sqrt(-2)",Expression.Angle.DEG,0,false)==null,
            "negative real radicand not fabricated");
        check(SymbolicMath.format("sin(20)",Expression.Angle.DEG,Math.sin(Math.toRadians(20)),false)==null,
            "nonstandard angle falls back to numeric evaluator");
        check(SymbolicMath.format("1/0",Expression.Angle.DEG,Double.POSITIVE_INFINITY,false)==null,
            "undefined numeric result never formatted exact");
        eq("−3 1/4",SymbolicMath.format("-13/4",Expression.Angle.DEG,-3.25,true),"signed mixed result");
    }
    static void physical(){
        eq("nPr",PhysicalKeyMap.shiftToken(false,"×"),"ES SHIFT times");
        eq("nCr",PhysicalKeyMap.shiftToken(false,"÷"),"ES SHIFT divide");
        eq("rnd(",PhysicalKeyMap.shiftToken(false,"0"),"ES SHIFT zero");
        eq("rand",PhysicalKeyMap.shiftToken(false,"."),"ES SHIFT decimal");
        eq("DRG▶",PhysicalKeyMap.shiftLegend(false,"Ans"),"ES SHIFT Ans");
        eq(null,PhysicalKeyMap.shiftToken(false,"Ans"),"ES DRG is a menu not statement colon");
        eq("a",PhysicalKeyMap.esMemoryLetter("(-)"),"ES ALPHA A / STO A");
        eq("x",PhysicalKeyMap.alphaToken(")"),"ES ALPHA X");
        eq(5040.,Expression.eval("10nPr4",Expression.Angle.DEG).re,"infix nPr eval");
        eq(210.,Expression.eval("10nCr4",Expression.Angle.DEG).re,"infix nCr eval");
        eq(5040.,Expression.eval("npr(10,4)",Expression.Angle.DEG).re,"catalog permutation legacy");
        eq(Math.PI/6,Expression.eval("angledeg(30)",Expression.Angle.RAD).re,"ES DRG degree tag in RAD mode");
        eq(4,PhysicalMenus.CW_SETTINGS.length,"CW settings groups");
        eq("Input/Output",PhysicalMenus.CW_CALC[0],"CW calc first option");
        eq("Digit Separator",PhysicalMenus.CW_CALC[7],"CW calc last physical option");
        eq("Reset",PhysicalMenus.CW_SETTINGS[2],"CW reset position");
        eq("MultiLine Font",PhysicalMenus.CW_SYSTEM[2],"CW system font");
        check(PhysicalMenus.cwCanOpenWithRight("CW • SETTINGS",1),"CW right enters hierarchy");
        check(!PhysicalMenus.cwCanOpenWithRight("CW • SETTINGS",3),"CW right not selecting Get Started leaf");
        check(!PhysicalMenus.cwCanOpenWithRight("CW • Norm",1),"CW right not selecting radio choice");
        check(!PhysicalMenus.cwUsesNumberShortcut()&&PhysicalMenus.esUsesNumberShortcut(),
            "original CW cursor menus differ from ES number menus");
    }
    public static void main(String[] args){editor();symbolics();physical();
        System.out.println("PASS: "+assertions+" v3.3 MathIO tree, exact output, physical ES/CW menus and keys assertions");}
}
