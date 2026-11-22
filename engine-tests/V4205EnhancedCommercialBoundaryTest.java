import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;

/** v4.20.5: Enhanced-only numerical analysis + commercial correction input limits.
 * The physical ES/CW contracts are covered separately by the inherited suites. */
public final class V4205EnhancedCommercialBoundaryTest {
    private static int assertions;
    static void ok(boolean pass,String reason){assertions++;if(!pass)throw new AssertionError(reason);}
    static void eq(double actual,double expected,double tolerance,String reason){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,
                reason+" expected="+expected+" actual="+actual);
    }
    static void invalid(Runnable callback,String reason){
        boolean rejected=false;try{callback.run();}catch(IllegalArgumentException expected){rejected=true;}
        ok(rejected,reason);
    }
    static EnhancedGraphWorkspace graph(String formula){
        EnhancedGraphWorkspace g=new EnhancedGraphWorkspace(Expression.Angle.RAD,null);g.add(formula);return g;
    }
    static void graphs(){
        EnhancedGraphWorkspace quad=graph("x^2");
        eq(quad.integral(0,0,3),9,1e-5,"quadratic integral");
        eq(quad.integral(0,-2,2),16.0/3,1e-5,"symmetric polynomial integral");
        eq(quad.extremum(0,false).x,0,1e-5,"quadratic minimum x");
        eq(quad.extremum(0,false).y,0,1e-5,"quadratic minimum y");
        invalid(()->quad.extremum(0,true),"upward parabola no local max");
        EnhancedGraphWorkspace down=graph("4-(x-3)^2");
        eq(down.extremum(0,true).x,3,1e-5,"parabola maximum location");
        eq(down.extremum(0,true).y,4,1e-5,"parabola maximum value");
        invalid(()->down.extremum(0,false),"downward parabola has no min");
        EnhancedGraphWorkspace sine=graph("sin(x)");
        eq(sine.integral(0,0,Math.PI),2,1e-6,"sin integral");
        EnhancedGraphWorkspace recip=graph("1/x");
        eq(recip.integral(0,1,2),Math.log(2),1e-6,"reciprocal smooth interval");
        invalid(()->recip.integral(0,-1,1),"crossing the pole rejected");
        EnhancedGraphWorkspace sqrt=graph("sqrt(x)");
        eq(sqrt.integral(0,1,4),14.0/3,1e-5,"root smooth interval");
        invalid(()->sqrt.integral(0,-1,1),"nonreal domain rejected");
        EnhancedGraphWorkspace constant=graph("5");
        eq(constant.integral(0,-2,2),20,1e-8,"constant integral");
        invalid(()->constant.extremum(0,true),"flat function has no isolated maximum");
        invalid(()->constant.extremum(0,false),"flat function has no isolated minimum");
        EnhancedGraphWorkspace monotone=graph("x");
        invalid(()->monotone.extremum(0,true),"monotonic no max");
        invalid(()->monotone.extremum(0,false),"monotonic no min");
        invalid(()->quad.integral(0,2,1),"reversed interval");
        invalid(()->quad.integral(0,1,1),"zero interval");
        invalid(()->quad.integral(0,Double.NaN,2),"nan bound");
        invalid(()->quad.integral(0,0,Double.POSITIVE_INFINITY),"nonfinite bound");
        invalid(()->quad.integral(1,0,2),"invalid curve index");
        invalid(()->quad.extremum(1,false),"invalid extremum index");
        HashMap<String,Complex> binding=new HashMap<>();
        binding.put("x",Complex.real(42));binding.put("ans",Complex.real(19));
        EnhancedGraphWorkspace bound=new EnhancedGraphWorkspace(Expression.Angle.RAD,binding);
        bound.add("x^2");bound.integral(0,0,3);bound.extremum(0,false);
        eq(binding.get("x").re,42,0,"numerical analysis does not mutate x");
        eq(binding.get("ans").re,19,0,"numerical analysis does not mutate Ans");
        ok(bound.formulas().size()==1,"analysis does not edit formula set");
        ok(!bound.showGrid()==false,"analysis does not modify grid");
        EnhancedGraphWorkspace degrees=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        degrees.add("sin(x)");
        eq(degrees.integral(0,0,180),360/Math.PI,1e-5,"degree sine integral respects mode");
        // The numerical methods are deterministic for a fixed state.
        eq(quad.integral(0,0,3),quad.integral(0,0,3),0,"deterministic integral");
    }
    static void commercial(){
        for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
            CommercialCalculator c=new CommercialCalculator(model);
            for(String key:new String[]{"2","0","+","1","0","="})c.press(key);
            c.reviewFromFirst();c.press("CORRECT");
            ok(c.correcting(),model+" correction selected");
            // Leading zeroes count as physical keystrokes, even when parsed value is small.
            c.correctStep("0000000000001","");
            ok(c.reviewableSteps().get(0).value.equals("20"),model+" 13-digit correction rejected");
            ok(c.value().compareTo(new BigDecimal("30"))==0,model+" rejected edit does not alter result");
            ok(c.grandTotal().compareTo(new BigDecimal("30"))==0,model+" rejected edit does not alter GT");
            // A 12-digit corrected operand is valid when the resulting arithmetic
            // remains within the physical display range.
            c.press("AC");
            for(String key:new String[]{"0","×","0","="})c.press(key);
            c.reviewFromFirst();c.press("CORRECT");
            for(int i=0;i<13;i++)c.press("9");
            c.press("CORRECT");
            ok(c.reviewableSteps().get(0).value.length()==12,model+" physical correction input limited to twelve digits");
            ok(c.error()==false,model+" bounded correction does not crash");
            CommercialCalculator other=new CommercialCalculator(model);
            ok(other.restoreState(c.saveState()),model+" bounded correction state roundtrips");
            ok(other.reviewableSteps().size()==3,model+" ledger retained after restoration");
        }
    }
    public static void main(String[] args){graphs();commercial();
        System.out.println("PASS: "+assertions+" v4.20.5 Enhanced calculus / commercial input boundary assertions");}
}
