import com.novacalc.app.math.*;
import java.util.HashMap;
import java.util.Map;

/** Representative manual-based mathematical paths, not a physical-hardware comparison. */
public final class V39ModeEngineTest {
    private static int assertions;
    private static void ok(boolean yes,String message){assertions++;if(!yes)throw new AssertionError(message);}
    private static void near(double actual,double expected,double tol,String message){ok(Double.isFinite(actual)&&Math.abs(actual-expected)<tol,message+" got "+actual);}
    private static void rejected(Runnable action,String message){
        try{action.run();throw new AssertionError(message+" incorrectly accepted");}
        catch(IllegalArgumentException|ArithmeticException correct){assertions++;}
    }
    public static void main(String[] args){
        MathIOEvaluator.Result direct=MathIOEvaluator.calculate(
            MathIODocument.parse("(1)/(2)+sqrt(9)"),Expression.Angle.DEG,
            java.util.Collections.<String,Complex>emptyMap(),
            java.util.Collections.<String,String>emptyMap());
        ok(direct.direct,"supported MathIO nodes use AST evaluator without text reparsing");
        near(direct.value.re,3.5,1e-12,"MathIO AST fraction/root arithmetic");
        // Casio CW Ratio: A:B=X:D and A:B=C:X with coefficient-zero errors.
        near(CWMath.ratio(3,8,12,true),4.5,1e-10,"Ratio unknown numerator");
        near(CWMath.ratio(1,2,10,false),20,1e-10,"Ratio unknown denominator");
        rejected(()->CWMath.ratio(0,1,2,true),"Ratio zero A");
        rejected(()->CWMath.ratio(1,0,2,true),"Ratio zero B");
        rejected(()->CWMath.ratio(1,2,0,false),"Ratio zero C");
        // Inequality degree 2-4, strict/non-strict and exceptional outcomes.
        String interval=CWMath.inequality(new double[]{1,2,-3},">=");
        ok(interval.contains("-3")&&interval.contains("1"),"x²+2x-3≥0 boundaries");
        ok("No Solution".equals(CWMath.inequality(new double[]{1,0,1},"<")),"No Solution");
        ok("All Real Numbers".equals(CWMath.inequality(new double[]{1,0,1},">")),"All Real Numbers");
        ok(CWMath.inequality(new double[]{1,0,0,0},">").contains("0"),"cubic strict root handling");
        // Numeric Solver: equation equals and implicit zero, selected variable, residual and failure.
        Map<String,Complex> variables=new HashMap<>();
        EquationSolver.Result r=EquationSolver.solve("x^2-2=0","x",1,Expression.Angle.DEG,variables,100);
        ok(r.converged,"CW Solver should converge");near(r.root,Math.sqrt(2),1e-9,"CW Solver root");
        near(r.residual,0,1e-10,"CW Solver residual");
        ok(EquationSolver.variables("x^2+B=0").length==2,"Solver variable selection");
        variables.put("b",Complex.real(4));
        EquationSolver.Result second=EquationSolver.solve("x^2-B/2=0","x",1,Expression.Angle.DEG,variables,100);
        ok(second.converged,"Solver with memory variable");
        rejected(()->EquationSolver.solve("x+1=2=3","x",1,Expression.Angle.DEG,variables,100),"malformed equality");
        // Mixed-base commands must accept hex digits inside an h(...) operand even in BIN mode.
        BaseNCalculator base=new BaseNCalculator(true);
        base.choose(BaseNMath.Base.BIN);
        base.insert("11");base.insert("+");base.insert("h(");base.insert("1");base.insert("F");base.insert(")");
        ok(base.execute()==34,"binary 11 + hex 1F = 34 decimal");
        base.choose(BaseNMath.Base.HEX);ok(base.answer().endsWith("22"),"base conversion after result");
        BaseNCalculator capped=new BaseNCalculator(true);
        rejected(()->capped.insert("F"),"F is invalid in decimal Base-N");
        near(CWMath.normalPdf(36,35,2),Math.exp(-0.125)/(2*Math.sqrt(2*Math.PI)),1e-12,"Normal PD");
        near(ProbabilityMath.binomialCdf(5,2,.5),.5,1e-12,"Binomial CD");
        near(VectorMath.dot(new double[]{1,2},new double[]{3,4}),11,1e-12,"Vector dot product");
        EquationMath.Solution linear=EquationMath.solve(new double[][]{{1,1},{1,-1}},new double[]{5,1});
        ok(linear.type==EquationMath.Solution.Type.UNIQUE,"2 unknowns unique system");
        near(linear.values[0],3,1e-10,"simul equation x");near(linear.values[1],2,1e-10,"simul equation y");
        System.out.println("PASS: "+assertions+" v3.9 documented numerical mode assertions");
    }
}
