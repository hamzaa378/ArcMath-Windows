import com.novacalc.app.math.*;
import java.util.*;

/** v3.7 MathIO behavior contract; source simulator, not actual calculator-hardware evidence. */
public final class V37MathIOAcceptanceTest {
    private static int assertions,scenarios;
    private static void ok(boolean yes,String why){assertions++;if(!yes)throw new AssertionError(why);}
    private static void eq(Object expected,Object actual,String why){ok(Objects.equals(expected,actual),why+" expected="+expected+" actual="+actual);}
    private static void approx(double expected,double actual,String why){ok(Math.abs(expected-actual)<1e-9,why+" expected="+expected+" actual="+actual);}
    private static void scenario(String name,Runnable test){test.run();scenarios++;}
    private static void reject(Runnable test,String why){boolean thrown=false;try{test.run();}catch(IllegalArgumentException expected){thrown=true;}ok(thrown,why);}
    private static NaturalMathEditor.Edit type(NaturalMathEditor.Edit e,String v){return NaturalMathEditor.insertText(e.text,e.cursor,v);}
    private static NaturalMathEditor.Edit move(NaturalMathEditor.Edit e,String dir){return new NaturalMathEditor.Edit(e.text,NaturalMathEditor.move(e.text,e.cursor,dir));}
    private static void checkCaret(String text){
        for(int caret=0;caret<=text.length();caret++){
            NaturalMathLayout.Plan layout=NaturalMathLayout.layout(text,caret,20);
            ok(layout.containsCaret(),"display retains caret at serialized offset "+caret+" in "+text);
            ok(Float.isFinite(layout.caretX)&&layout.caretX>=0&&layout.caretX<=layout.width+.1f,
                    "caret X is within the 2D expression at "+caret+" in "+text);
        }
    }
    private static void test(){
        scenario("empty fraction",()->eq("()/()",NaturalMathEditor.fraction("",0).text,"fraction slots"));
        scenario("numerator/denominator",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.fraction("",0);
            e=type(e,"3");e=move(e,"RIGHT");e=type(e,"4");
            eq("(3)/(4)",e.text,"typed fraction");
            approx(.75,Expression.eval(e.text,Expression.Angle.DEG).re,"fraction evaluation");
        });
        scenario("mixed number",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.mixed("",0);
            e=type(e,"2");e=move(e,"RIGHT");e=type(e,"1");e=move(e,"RIGHT");e=type(e,"3");
            eq("mixed(2,1,3)",e.text,"mixed slots");
        });
        scenario("power",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.power("2",1);e=type(e,"4");
            eq("2^(4)",e.text,"power exponent");
            approx(16,Expression.eval(e.text,Expression.Angle.DEG).re,"power numerical");
        });
        scenario("log base",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.logBase("",0);e=type(e,"2");e=move(e,"RIGHT");e=type(e,"8");
            eq("logab(2,8)",e.text,"log base argument");
            approx(3,Expression.eval(e.text,Expression.Angle.DEG).re,"log result");
        });
        scenario("indexed root",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.indexedRoot("",0);e=type(e,"3");e=move(e,"RIGHT");e=type(e,"8");
            eq("nroot(3,8)",e.text,"root index and argument");
            approx(2,Expression.eval(e.text,Expression.Angle.DEG).re,"root result");
        });
        scenario("square root",()->eq("sqrt()",NaturalMathEditor.squareRoot("",0).text,"editable radical"));
        scenario("cube root",()->eq("cbrt()",NaturalMathEditor.cubeRoot("",0).text,"editable cube radical"));
        scenario("absolute value",()->eq("abs()",NaturalMathEditor.absolute("",0).text,"editable abs"));
        scenario("integral slots",()->eq("intg(,,)",NaturalMathEditor.integral("",0).text,"integral bounds"));
        scenario("derivative slots",()->eq("diff(,)",NaturalMathEditor.derivative("",0).text,"derivative input"));
        scenario("sum slots",()->eq("sigma(,,)",NaturalMathEditor.summation("",0).text,"sum bounds"));
        scenario("nested tree",()->{
            MathTemplateTree t=MathTemplateTree.parse("logab(2,nroot(3,sqrt((4)/(9))))");
            eq(4,t.templates().size(),"nested tree counts");
            ok(t.roots().size()==1&&t.roots().get(0).children.size()==1,"parent-child nesting");
        });
        scenario("source snap",()->{
            String s="logab(2,8)";MathTemplateTree tree=MathTemplateTree.parse(s);
            eq(6,tree.snapCaret(5),"hidden function prefix moves into base slot");
            eq(7,tree.snapCaret(7),"cursor stays on visible base-slot boundary");
        });
        scenario("hidden source display cursor",()->{
            checkCaret("sqrt((1)/(2))");checkCaret("logab(2,nroot(3,sqrt((4)/(9))))");
        });
        scenario("invisible internal indices",()->{
            NaturalMathLayout.Plan before=NaturalMathLayout.layout("sqrt(4)",0,20);
            NaturalMathLayout.Plan inside=NaturalMathLayout.layout("sqrt(4)",5,20);
            NaturalMathLayout.Plan after=NaturalMathLayout.layout("sqrt(4)",7,20);
            ok(before.caretX<inside.caretX&&inside.caretX<after.caretX,"caret tracks radical instead of jumping to end");
        });
        scenario("active field contrast",()->{
            NaturalMathLayout.Plan base=NaturalMathLayout.layout("logab(2,8)",6,20);
            boolean baseLit=false,argumentDim=false;
            for(NaturalMathLayout.Glyph g:base.glyphs){if(g.text.equals("2"))baseLit=g.active;if(g.text.equals("8"))argumentDim=!g.active;}
            ok(baseLit&&argumentDim,"base selected / argument dimmed");
        });
        scenario("selection inside fraction",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.replaceSelection("(17)/(6)",2,3,"2");
            eq("(12)/(6)",e.text,"partial numerator change");
        });
        scenario("atomic fraction replacement",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.replaceSelection("1+(7)/(6)+2",2,9,"sqrt(2)");
            eq("1+sqrt(2)+2",e.text,"replace complete fraction");
        });
        scenario("reject split of fraction bar",()->{
            reject(()->NaturalMathEditor.replaceSelection("1+(7)/(6)+2",4,7,"9"),"fraction delimiter protected");
        });
        scenario("reject split of function prefix",()->{
            reject(()->NaturalMathEditor.replaceSelection("1+sqrt(2)",3,8,"7"),"radical syntax protected");
        });
        scenario("replace entire nested root",()->{
            String s="1+sqrt((7)/(6))+2";
            MathTemplateTree tree=MathTemplateTree.parse(s);
            NaturalMathEditor.Edit e=tree.replaceTemplate(tree.roots().get(0),"sqrt(9)");
            eq("1+sqrt(9)+2",e.text,"replace nested root subtree");
        });
        scenario("wrap selected numerator",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.wrapSelection("(7)/(6)",1,2,"sqrt");
            eq("(sqrt(7))/(6)",e.text,"wrap numerator");
        });
        scenario("wrap entire fraction",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.wrapSelection("1+(7)/(6)",2,9,"sin");
            eq("1+sin((7)/(6))",e.text,"argument capture");
        });
        scenario("unmatched function close at EXE",()->{
            String s=NaturalMathEditor.completeForEvaluation("sin(30");eq("sin(30)",s,"implicit close");
            approx(.5,Expression.eval(s,Expression.Angle.DEG).re,"natural trig calculation");
        });
        scenario("multi-level omitted close",()->{
            String s=NaturalMathEditor.completeForEvaluation("1+(2+3");eq("1+(2+3)",s,"nested close");
            approx(6,Expression.eval(s,Expression.Angle.DEG).re,"evaluate nested sum");
        });
        scenario("log incomplete at EXE",()->{
            String s=NaturalMathEditor.completeForEvaluation("logab(2,8");eq("logab(2,8)",s,"log close");
            approx(3,Expression.eval(s,Expression.Angle.DEG).re,"calculate log");
        });
        scenario("incomplete operator stays invalid",()->{
            eq("sin(30+",NaturalMathEditor.completeForEvaluation("sin(30+"),"invalid stays invalid");
            reject(()->NaturalMathEditor.completeForEvaluation("1+(2))"),"unbalanced closing parentheses rejected");
        });
        scenario("horizontal scrolling",()->{
            String line="1234567890".repeat(85);
            NaturalMathLayout.Plan left=NaturalMathLayout.layout(line,2,18);
            NaturalMathLayout.Plan center=NaturalMathLayout.layout(line,line.length()/2,18);
            NaturalMathLayout.Plan right=NaturalMathLayout.layout(line,line.length()-2,18);
            ok(left.width>5000&&left.caretX<center.caretX&&center.caretX<right.caretX,
                "850-char input remains mathematically laid out with a movable caret");
        });
        scenario("renderer length guard",()->{
            reject(()->NaturalMathLayout.layout("x".repeat(4001),5,20),"maximum safe length");
            ok(NaturalMathLayout.layout("x".repeat(600),300,20).containsCaret(),"600-character layout accepted");
        });
        scenario("structural undo navigation",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.squareRoot("",0);
            e=NaturalMathEditor.fraction(e.text,e.cursor);e=type(e,"2");e=move(e,"RIGHT");e=type(e,"7");
            String original=e.text;
            e=NaturalMathEditor.backspace(e.text,e.cursor);
            eq("sqrt((2)/())",e.text,"denominator deleted without corrupting frame");
            e=type(e,"9");eq("sqrt((2)/(9))",e.text,"typing in empty slot");
            ok(!original.equals(e.text),"actual edit rather than broken serialization");
        });
        scenario("10 exponent natural key",()->{
            NaturalMathEditor.Edit e=NaturalMathEditor.tenPower("",0);
            e=type(e,"3");eq("10^(3)",e.text,"shift-log serializer");
            approx(1000,Expression.eval(e.text,Expression.Angle.DEG).re,"ten power evaluates");
            NaturalMathLayout.Plan p=NaturalMathLayout.layout(e.text,e.cursor,20);
            ok(p.glyphs.stream().anyMatch(g->g.text.equals("3")&&g.y<0),"10 exponent raised");
        });
        scenario("e exponent natural display",()->{
            NaturalMathLayout.Plan p=NaturalMathLayout.layout("exp(2)",4,20);
            ok(p.glyphs.stream().anyMatch(g->g.text.equals("e")),"exponential rendered e");
            ok(p.glyphs.stream().noneMatch(g->g.text.contains("exp")),"serializer token hidden");
            ok(p.glyphs.stream().anyMatch(g->g.text.equals("2")&&g.y<0),"e exponent raised");
        });
        scenario("inverse trig real glyph",()->{
            NaturalMathLayout.Plan p=NaturalMathLayout.layout("asin(0.5)",5,20);
            ok(p.glyphs.stream().anyMatch(g->g.text.equals("sin⁻¹")),"inverse sine displayed in textbook form");
            ok(p.glyphs.stream().noneMatch(g->g.text.contains("asin")),"inverse-trig parser name hidden");
            approx(30,Expression.eval("asin(0.5)",Expression.Angle.DEG).re,"inverse sine result");
        });
        scenario("ordinary unary functions use protected slots",()->{
            for(String fn:new String[]{"sin","cos","tan","asin","acos","atan","ln","log","exp"}){
                NaturalMathEditor.Edit e=NaturalMathEditor.function("",0,fn);
                eq(fn+"()",e.text,fn+" template serializer");
                e=type(e,"2");eq(fn+"(2)",e.text,fn+" argument insertion");
                MathTemplateTree tree=MathTemplateTree.parse(e.text);
                ok(tree.roots().size()==1&&tree.roots().get(0).kind==MathTemplateTree.Kind.FUNCTION,
                        fn+" has a protected AST slot");
            }
        });
        scenario("selection fuzz",()->{
            Random r=new Random(370991);
            for(int i=0;i<400;i++){
                String s="sqrt(("+(r.nextInt(1000)+1)+")/("+(r.nextInt(1000)+1)+"))";
                MathTemplateTree t=MathTemplateTree.parse(s);
                MathTemplateTree.Template fraction=null;
                for(MathTemplateTree.Template node:t.templates())if(node.kind==MathTemplateTree.Kind.FRACTION){fraction=node;break;}
                ok(fraction!=null,"fuzz fraction found");
                NaturalMathEditor.Edit edited=t.replaceTemplate(fraction,"(2)/(3)");
                ok(edited.text.equals("sqrt((2)/(3))"),"fuzz replaces whole subtree");
                NaturalMathLayout.Plan p=NaturalMathLayout.layout(edited.text,edited.cursor,20);
                ok(p.containsCaret(),"fuzz post-edit caret visible");
            }
        });
        System.out.println("PASS: "+scenarios+" v3.7 MathIO scenarios, "+assertions+" assertions");
    }
    public static void main(String[] args){test();}
}
