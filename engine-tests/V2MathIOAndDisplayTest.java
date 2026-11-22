import com.novacalc.app.math.*;
import java.util.*;

/** v2.0 structural layout, cursor, adaptive geometry and display-setting contracts. */
public final class V2MathIOAndDisplayTest {
    private static int count;
    static void require(boolean pass,String description){count++;if(!pass)throw new AssertionError(description);}
    static void geometry(NaturalMathLayout.Plan layout,String title){
        require(Float.isFinite(layout.width)&&layout.width>0,title+": positive finite width");
        require(Float.isFinite(layout.top)&&Float.isFinite(layout.bottom)&&layout.bottom>layout.top,title+": bounded height");
        require(layout.containsCaret(),title+": cursor is visible");
        require(layout.glyphs.size()<300,title+": finite glyph count");
        for(NaturalMathLayout.Glyph glyph:layout.glyphs){
            require(Float.isFinite(glyph.x)&&Float.isFinite(glyph.y)&&glyph.size>0,title+": finite glyph position");
        }
        for(NaturalMathLayout.Rule rule:layout.rules){
            require(rule.x2>rule.x1,title+": positive horizontal rule");
            require(Float.isFinite(rule.y1)&&Float.isFinite(rule.y2),title+": finite rule height");
        }
    }
    static void math(String expression,int minRules){
        NaturalMathLayout.Plan plan=NaturalMathLayout.layout(expression,expression.length(),21);
        geometry(plan,expression);
        require(plan.rules.size()>=minRules,expression+": fraction/root rule count");
    }
    static void eq(String actual,String expected,String description){require(expected.equals(actual),description+" expected="+expected+" got="+actual);}
    public static void main(String[] args){
        math("",0);math("2+3*4",0);math("(13)/(4)",1);
        math("mixed(3,1,4)",1);math("2^(3+1)",0);
        math("1+2^(3)+5",0);math("sqrt(16)",1);
        math("cbrt(27)",1);math("3+sqrt(4)",1);
        math("(1+sqrt(2))/(3^(4))",2);
        math("((1)/(2))/((3)/(4))",3);
        math("sqrt((1)/(3)+2^(3))",2);
        math("mixed(3,(1)/(2),4)",2);
        math("(-2)/(sqrt(3)+1)",2);
        math("x^(2)+sqrt(4)+mixed(1,2,3)",2);
        NaturalMathLayout.Plan pow=NaturalMathLayout.layout("2^(3)",3,21);
        require(pow.glyphs.size()>=2,"power has base and exponent glyphs");
        NaturalMathLayout.Glyph base=null,exponent=null;
        for(NaturalMathLayout.Glyph g:pow.glyphs){
            if(g.text.startsWith("2"))base=g;
            if(g.text.contains("3"))exponent=g;
        }
        require(base!=null&&exponent!=null&&exponent.y<base.y,"exponent is above base");
        require(exponent.size<base.size,"exponent uses smaller type");
        for(String formula:new String[]{"(1)/(2)","2^(3+1)","sqrt(49)","mixed(2,1,3)","(sqrt(2))/(3^(4))"}){
            // Regression: even intermediary calculator keystrokes must not crash a frame.
            for(int caret=0;caret<=formula.length();caret++){
                NaturalMathLayout.Plan p=NaturalMathLayout.layout(formula,caret,20);
                require(p.containsCaret(),"cursor visible at "+caret+" in "+formula);
                require(Float.isFinite(p.width)&&p.width>0,"width finite at "+caret);
            }
        }
        NaturalMathLayout.Plan small=NaturalMathLayout.layout("(2)/(3)",3,10);
        NaturalMathLayout.Plan large=NaturalMathLayout.layout("(2)/(3)",3,30);
        require(large.width>small.width,"layout respects font size");
        for(String invalid:new String[]{"abc", "2^(3", "sqrt(", "mixed(2,3", "(1)/(2"}){
            NaturalMathLayout.Plan result=NaturalMathLayout.layout(invalid,invalid.length(),21);
            require(result.width>0,"incomplete input still drawable: "+invalid);
        }
        try{NaturalMathLayout.layout("1",2,20);throw new AssertionError("cursor out of range allowed");}
        catch(IllegalArgumentException expected){count++;}
        try{NaturalMathLayout.layout("1",1,-2);throw new AssertionError("negative text size allowed");}
        catch(IllegalArgumentException expected){count++;}
        try{NaturalMathLayout.layout("x".repeat(4001),5,18);throw new AssertionError("unbounded layout allowed");}
        catch(IllegalArgumentException expected){count++;}
        DisplayFormat d=new DisplayFormat();
        eq(d.format(-.5),"-0.5","default Norm sign/precision");
        eq(d.format(1234567.5),"1234567.5","grouping off initially");
        d.setDigitSeparator(true);
        eq(d.format(1234567.5),"1,234,567.5","grouping with dot decimal");
        eq(d.format(-1250000),"-1,250,000","negative integer grouping");
        eq(d.format(123.456),"123.456","no unnecessary grouping");
        d.setDecimalComma(true);
        eq(d.format(1234567.5),"1.234.567,5","comma decimal and grouping");
        eq(d.format(-.5),"-0,5","comma decimal on negative fraction");
        eq(d.format(1234),"1.234","comma decimal integer grouping");
        d.setDigitSeparator(false);
        eq(d.format(1234567.5),"1234567,5","grouping can be disabled independently");
        eq(d.complex(new Complex(2.5,-.5)),"2,5 − 0,5i","complex display obeys decimal mark");
        d.set(DisplayFormat.Mode.FIX,3);
        eq(d.format(-.5),"-0,500","FIX retains requested padding with decimal comma");
        d.set(DisplayFormat.Mode.SCI,4);
        eq(d.format(1234567.5),"1,235E+06","scientific notation decimal comma");
        d.setDecimalComma(false);d.setDigitSeparator(false);
        eq(d.format(1234567.5),"1.235E+06","scientific notation default mark");
        System.out.println("PASS: "+count+" v2.0 nested MathIO layout, caret and display-settings assertions");
    }
}
