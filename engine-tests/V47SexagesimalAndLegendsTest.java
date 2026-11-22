import com.novacalc.app.math.*;
import java.util.*;

/** Numerical/legend parity for CW SHIFT + plus and SHIFT + right-paren. */
public final class V47SexagesimalAndLegendsTest {
    static int checks;
    static void ok(boolean cond,String msg){checks++;if(!cond)throw new AssertionError(msg);}
    static void near(String source,Expression.Angle unit,double expected){
        double actual=Expression.eval(source,unit).re;
        ok(Math.abs(actual-expected)<1e-9,source+" expected "+expected+" actual "+actual);
        double ast=MathIOEvaluator.eval(MathIODocument.parse(source),unit,
            Collections.emptyMap(),Collections.emptyMap()).re;
        ok(Math.abs(actual-ast)<1e-12,source+" must use one AST evaluator");
    }
    static void failure(String source){
        try{Expression.eval(source,Expression.Angle.DEG);throw new AssertionError("Accepted invalid DMS: "+source);}
        catch(IllegalArgumentException expected){checks++;}
    }
    public static void main(String[] args){
        ok("°".equals(PhysicalKeyMap.shiftToken(true,"+")),"CW SHIFT + inserts DMS");
        ok("°′″".equals(PhysicalKeyMap.shiftLegend(true,"+")),"CW '+' gold legend");
        ok(",".equals(PhysicalKeyMap.shiftToken(true,")")),"CW SHIFT ')' inserts comma");
        ok(",".equals(PhysicalKeyMap.shiftLegend(true,")")),"CW ')' gold comma");
        ok(PhysicalKeyMap.shiftToken(false,"+")==null,"ES '+' keeps ES behavior");
        ok(PhysicalKeyMap.shiftLegend(false,"+").isEmpty(),"ES '+' has no invented CW DMS legend");
        ok("nPr".equals(PhysicalKeyMap.shiftLegend(false,"×")),"ES × shows permutation");
        ok("nCr".equals(PhysicalKeyMap.shiftLegend(false,"÷")),"ES ÷ shows combination");
        ok("log".equals(PhysicalKeyMap.shiftLegend(true,"x²")),"CW x² secondary log");
        ok("ln".equals(PhysicalKeyMap.shiftLegend(true,"log□")),"CW log-base secondary ln");
        near("2°20°30°",Expression.Angle.DEG,2+20d/60+30d/3600);
        near("2°20°30°+0°9°30°",Expression.Angle.DEG,2.5);
        near("3°30°",Expression.Angle.DEG,3.5);
        near("30°",Expression.Angle.DEG,30);
        near("sin(30°)",Expression.Angle.DEG,.5);
        near("2°20°30°",Expression.Angle.RAD,Math.toRadians(2+20d/60+30d/3600));
        near("2°20°30°",Expression.Angle.GRAD,(2+20d/60+30d/3600)*10/9);
        near("-2°20°30°",Expression.Angle.DEG,-(2+20d/60+30d/3600));
        failure("2°60°");failure("2°20°60°");
        ok(SexagesimalMath.hasDmsInput("2°20°30°"),"DMS source recognition");
        ok(!SexagesimalMath.hasDmsInput("sin(30°)+cos(45°)"),"Independent degree-postfix trig not DMS");
        ok("2°30′0″".equals(SexagesimalMath.format(2.5,Expression.Angle.DEG)),"DMS result display");
        ok("−2°30′0″".equals(SexagesimalMath.format(-2.5,Expression.Angle.DEG)),"Signed DMS result display");
        ok("2°30′0″".equals(SexagesimalMath.format(Math.toRadians(2.5),Expression.Angle.RAD)),"RAD display converted to DMS");
        ok("1°0′0″".equals(SexagesimalMath.format(1.0/0.9,Expression.Angle.GRAD)),"GRAD display converted to DMS");
        System.out.println("PASS: "+checks+" DMS AST, validation, rendering, and ES/CW legend assertions");
    }
}
