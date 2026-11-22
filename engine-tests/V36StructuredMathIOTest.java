import com.novacalc.app.math.*;
import java.util.*;

/** Strict source/slot contracts for the v3.6 natural mathematical editor. */
public final class V36StructuredMathIOTest {
    private static int checks=0;
    static void ok(boolean p,String m){checks++;if(!p)throw new AssertionError(m);}
    static void eq(Object a,Object b,String m){ok(Objects.equals(a,b),m+" expected="+a+" got="+b);}
    static void approx(double a,double b,String m){ok(Math.abs(a-b)<1e-9,m+" expected="+a+" got="+b);}
    static NaturalMathEditor.Edit type(NaturalMathEditor.Edit e,String v){return NaturalMathEditor.insertText(e.text,e.cursor,v);}
    static NaturalMathEditor.Edit arrow(NaturalMathEditor.Edit e,String dir){return new NaturalMathEditor.Edit(e.text,NaturalMathEditor.move(e.text,e.cursor,dir));}
    static void balanced(String s){int level=0;for(char c:s.toCharArray()){
        if(c=='(')level++;if(c==')')level--;ok(level>=0,"parenthesis never closes too early: "+s);
    }eq(0,level,"balanced expression "+s);}
    static void fields(){
        NaturalMathEditor.Edit e=NaturalMathEditor.logBase("",0);
        eq("logab(,)",e.text,"logarithm is a two-slot source node");
        eq(6,e.cursor,"initial log-base caret");
        e=type(e,"2");e=arrow(e,"RIGHT");e=type(e,"8");
        eq("logab(2,8)",e.text,"logarithm keyed base then argument");
        approx(3,Expression.eval(e.text,Expression.Angle.DEG).re,"log-base evaluator");
        e=NaturalMathEditor.closeTemplate(e.text,e.cursor);
        eq(e.text.length(),e.cursor,"closing log template skips serializer punctuation");
        NaturalMathLayout.Plan plan=NaturalMathLayout.layout("logab(2,8)",8,23);
        ok(plan.glyphs.stream().anyMatch(g->g.text.contains("log")),"log symbol visible");
        ok(plan.glyphs.stream().noneMatch(g->g.text.contains("logab")),"parser token hidden from screen");
        ok(plan.containsCaret(),"base-log caret visible");
        e=NaturalMathEditor.indexedRoot("",0);eq("nroot(,)",e.text,"indexed-root source node");
        e=type(e,"3");e=arrow(e,"RIGHT");e=type(e,"8");
        eq("nroot(3,8)",e.text,"indexed-root index before radicand");
        approx(2,Expression.eval(e.text,Expression.Angle.DEG).re,"indexed-root numerical evaluator");
        plan=NaturalMathLayout.layout(e.text,e.cursor,23);
        ok(plan.fractionBars()>=1,"root overbar drawn");
        ok(plan.glyphs.stream().anyMatch(g->g.text.contains("√")),"root symbol drawn");
        ok(plan.glyphs.stream().noneMatch(g->g.text.contains("nroot")),"indexed-root syntax hidden");
    }
    static void nesting(){
        NaturalMathEditor.Edit root=NaturalMathEditor.squareRoot("",0);
        NaturalMathEditor.Edit f=NaturalMathEditor.fraction(root.text,root.cursor);
        eq("sqrt(()/())",f.text,"fraction inserted inside radical slot");
        f=type(f,"1");f=arrow(f,"RIGHT");f=type(f,"2");
        eq("sqrt((1)/(2))",f.text,"fraction fields populated inside root");
        approx(Math.sqrt(.5),Expression.eval(f.text,Expression.Angle.DEG).re,"nested evaluation");
        MathTemplateTree tree=MathTemplateTree.parse(f.text);
        eq(f.text,tree.serialize(),"tree serializer round trip");
        ok(tree.roots().size()==1,"single outer root");
        eq(MathTemplateTree.Kind.ROOT,tree.roots().get(0).kind,"outer root kind");
        eq(1,tree.roots().get(0).children.size(),"nested fraction linked as child");
        eq(MathTemplateTree.Kind.FRACTION,tree.roots().get(0).children.get(0).kind,"fraction child kind");
        eq(f.text,tree.roots().get(0).serialize(f.text),"root span exact");
        NaturalMathLayout.Plan plan=NaturalMathLayout.layout(f.text,f.cursor,24);
        ok(plan.containsCaret(),"nested caret is visible");
        ok(plan.fractionBars()>=2,"nested fraction and radical both have overbars");
        balanced(f.text);
        NaturalMathEditor.Edit undo=NaturalMathEditor.backspace(f.text,f.cursor);
        eq("sqrt((1)/())",undo.text,"DEL edits denominator content without damaging fraction");
        undo=NaturalMathEditor.backspace(undo.text,undo.cursor);
        eq(undo.text,"sqrt((1)/())","DEL at empty denominator keeps punctuation");
        eq(2,MathTemplateTree.parse(undo.text).templates().size(),"templates survive boundary DEL");
        NaturalMathEditor.Edit abs=NaturalMathEditor.absolute("",0);
        eq("abs()",abs.text,"absolute-value MathIO template");
        abs=type(abs,"-7");eq("abs(-7)",abs.text,"absolute-value editable argument");
        approx(7,Expression.eval(abs.text,Expression.Angle.DEG).re,"absolute value evaluates");
        NaturalMathLayout.Plan absPlan=NaturalMathLayout.layout(abs.text,abs.cursor,24);
        ok(absPlan.glyphs.stream().filter(g->g.text.equals("|")).count()==2,
            "absolute-value argument is framed by both bars");
        abs=NaturalMathEditor.backspace(abs.text,abs.text.length());
        eq("",abs.text,"DEL after absolute template is atomic");
        NaturalMathEditor.Edit atomic=NaturalMathEditor.backspace("5+sqrt((1)/(2))",15);
        eq("5+",atomic.text,"DEL after full function removes function as a unit");
    }
    static void structure(){
        String expr="logab(2,nroot(3,sqrt((4)/(9))))";
        MathTemplateTree tree=MathTemplateTree.parse(expr);
        eq(4,tree.templates().size(),"four levels of different nested templates");
        eq(1,tree.roots().size(),"one top-level expression root");
        eq(MathTemplateTree.Kind.LOG_BASE,tree.roots().get(0).kind,"top logarithm");
        ok(tree.roots().get(0).children.size()==1,"root child exists");
        approx(Math.log(Math.cbrt(2.0/3))/Math.log(2),Expression.eval(expr,Expression.Angle.DEG).re,
            "nested numerical expression remains evaluated through existing engine");
        balanced(expr);
        // Regression: the lower integral/sigma limit must be BELOW the glyph
        // and the upper limit ABOVE it, not reversed as in previous layouts.
        for(String calculus:new String[]{"intg(x^2,0,3)","sigma(x^2,0,3)"}){
            NaturalMathLayout.Plan limits=NaturalMathLayout.layoutResult(calculus,24);
            float lo=Float.NaN,hi=Float.NaN;
            for(NaturalMathLayout.Glyph g:limits.glyphs){
                if(g.text.equals("0"))lo=g.y;
                if(g.text.equals("3"))hi=g.y;
            }
            ok(Float.isFinite(lo)&&Float.isFinite(hi)&&lo>hi,
                "calculus lower bound must display below the upper bound: "+calculus);
        }
        NaturalMathLayout.Plan layout=NaturalMathLayout.layout(expr,17,20);
        ok(layout.fractionBars()>=2,"combined radical and fraction overbars");
        ok(layout.containsCaret(),"depth-three slot caret");
        eq("(5)/(9)",NaturalMathEditor.fraction("5",1).text.replace("()", "(9)"),"number captured into numerator");
        eq("sin(sqrt(2))",NaturalMathEditor.wrapPreviousInFunction("sqrt(2)",7,"sin").text,
            "INS accepts entire nested function argument");
        eq("1+cos((7)/(6))",NaturalMathEditor.wrapPreviousInFunction("1+(7)/(6)",9,"cos").text,
            "INS accepts fraction as one argument");
        eq("1+2+sin(3)",NaturalMathEditor.wrapPreviousInFunction("1+2+3",5,"sin").text,
            "INS does not capture entire sum");
    }
    static void integrity(){
        // Reproducible randomized key-style edits; structural bytes must remain
        // intact even when a user navigates while fields are still incomplete.
        Random random=new Random(361991);
        String[] tokens={"0","1","2","7","x","+","-"};
        for(int trial=0;trial<100;trial++){
            NaturalMathEditor.Edit e=trial%2==0?NaturalMathEditor.fraction("",0):
                NaturalMathEditor.indexedRoot("",0);
            for(int i=0;i<22;i++){
                int action=random.nextInt(6);
                if(action<2)e=type(e,tokens[random.nextInt(tokens.length)]);
                else if(action==2)e=arrow(e,"LEFT");
                else if(action==3)e=arrow(e,"RIGHT");
                else if(action==4)e=NaturalMathEditor.backspace(e.text,e.cursor);
                else e=new NaturalMathEditor.Edit(e.text,Math.min(e.text.length(),e.cursor));
                ok(e.cursor>=0&&e.cursor<=e.text.length(),"caret stays inside expression");
                balanced(e.text);
                MathTemplateTree parsed=MathTemplateTree.parse(e.text);
                eq(e.text,parsed.serialize(),"serialization stable under key sequence");
                NaturalMathLayout.Plan drawn=NaturalMathLayout.layout(e.text,e.cursor,19);
                ok(drawn.width>0&&Float.isFinite(drawn.width),"layout remains drawable");
            }
        }
    }
    public static void main(String[] args){fields();nesting();structure();integrity();
        System.out.println("PASS: "+checks+" v3.6 structured MathIO assertions");}
}
