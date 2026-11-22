import com.novacalc.app.math.*;

/** Tests new ES/CW mixed number, improper fraction and superscript editing. */
public final class FractionPowerParityTest {
    static int n=0;
    static void check(boolean ok,String label){n++;if(!ok)throw new AssertionError(label);}
    static void close(double actual,double expected,String label){check(Math.abs(actual-expected)<1e-10*Math.max(1,Math.abs(expected)),label+" expected "+expected+" got "+actual);}
    static void fail(String s){boolean failed=false;try{Expression.eval(s,true);}catch(RuntimeException e){failed=true;}check(failed,"should fail: "+s);}
    static void fraction(){
        close(Expression.eval("mixed(2,1,3)",true).re,7d/3,"positive mixed input");
        close(Expression.eval("mixed(-2,1,3)",true).re,-7d/3,"negative mixed input");
        close(Expression.eval("-mixed(0,1,2)",true).re,-.5,"signed proper fraction");
        close(Expression.eval("mixed(2,1,3)+1/6",true).re,2.5,"mixed arithmetic");
        close(Expression.eval("mixed(1,2,3)^2",true).re,25d/9,"mixed power");
        close(Expression.eval("13/4",true).re,3.25,"improper fraction arithmetic");
        fail("mixed(1,4,3)");fail("mixed(1,1,0)");fail("mixed(1,1,-3)");
        fail("mixed(1,2)");fail("mixed(1,1,2,4)");fail("mixed(1.5,1,2)");
        check(FractionMath.format(13d/4,false,"bad").equals("13/4"),"improper result");
        check(FractionMath.format(13d/4,true,"bad").equals("3 1/4"),"mixed result");
        check(FractionMath.format(-13d/4,true,"bad").equals("−3 1/4"),"signed mixed result");
        check(FractionMath.format(-.5,true,"bad").equals("−1/2"),"negative proper result");
        check(FractionMath.format(2,false,"bad").equals("2"),"integer result remains integer");
        check(FractionMath.format(1d/3,false,"bad").equals("1/3"),"recurring fraction reduced");
        check(FractionMath.format(Math.sqrt(2),false,"decimal").equals("decimal"),"irrational not misrepresented");
        check(FractionMath.format(Math.PI,false,"decimal").equals("decimal"),"pi not approximated as exact fraction");
        check(FractionMath.fractionExpression("(2)/(3)+1/2"),"fraction expression auto detect");
        check(FractionMath.fractionExpression("mixed(2,1,3)+1/6"),"mixed expression auto detect");
        check(!FractionMath.fractionExpression("sin(30)/2"),"nonrational expression not auto fraction");
        check(!FractionMath.fractionExpression("0.1/2"),"decimal expression does not auto fraction");
        check(FractionMath.format(100000d/99999,false,"decimal").equals("decimal"),"denominator beyond cap");
    }
    static void editor(){
        NaturalMathEditor.Edit mix=NaturalMathEditor.mixed("",0);
        check(mix.text.equals("mixed(,,)")&&mix.cursor==6,"mixed three-slot template");
        check(NaturalMathEditor.move(mix.text,6,"RIGHT")==7,"whole to numerator");
        check(NaturalMathEditor.move(mix.text,7,"RIGHT")==8,"numerator to denominator");
        check(NaturalMathEditor.move(mix.text,8,"RIGHT")==9,"denominator exits template");
        check(NaturalMathEditor.move(mix.text,8,"UP")==7,"up denominator to numerator");
        check(NaturalMathEditor.move(mix.text,7,"DOWN")==8,"down numerator to denominator");
        check(NaturalMathEditor.move(mix.text,8,"LEFT")==7,"denominator back to numerator");
        check(NaturalMathEditor.backspace(mix.text,6).text.equals(""),"delete empty mixed template");
        NaturalMathEditor.Edit mix2=NaturalMathEditor.mixed("7+",2);
        check(mix2.text.equals("7+mixed(,,)")&&mix2.cursor==8,"mixed inserted after prefix");
        NaturalMathEditor.Edit emptyPower=NaturalMathEditor.power("",0);
        check(emptyPower.text.equals("()^()")&&emptyPower.cursor==1,"empty base becomes power template");
        check(NaturalMathEditor.move(emptyPower.text,1,"RIGHT")==4,"power base to exponent navigation");
        check(NaturalMathEditor.move(emptyPower.text,4,"LEFT")==1,"power exponent back to base navigation");
        check(NaturalMathEditor.backspace(emptyPower.text,1).text.isEmpty(),"delete empty power template");
        NaturalMathEditor.Edit afterPlus=NaturalMathEditor.power("2+",2);
        check(afterPlus.text.equals("2+()^()"),"power after operator uses empty base");
        NaturalMathEditor.Edit square=NaturalMathEditor.square("2",1);
        check(square.text.equals("2^(2)")&&square.cursor==5,"square as completed exponent");
        close(Expression.eval(square.text,true).re,4,"square evaluates");
        NaturalMathEditor.Edit power=NaturalMathEditor.power("2+3",3);
        check(power.text.equals("2+3^()")&&power.cursor==5,"power creates exponent field");
        check(NaturalMathEditor.move("2^(3)",3,"RIGHT")==4,"cursor traverses exponent");
        close(Expression.eval("2^(3+1)",true).re,16,"multi-term exponent");
        close(Expression.eval("2^(3)^2",true).re,512,"power precedence");
        close(Expression.eval("(-2)^3",true).re,-8,"negative base power");
    }
    public static void main(String[] args){fraction();editor();System.out.println("PASS: "+n+" new fraction, mixed, power and cursor checks");}
}
