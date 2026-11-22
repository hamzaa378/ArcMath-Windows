import com.novacalc.app.math.*;
import java.util.*;

/** Direct mathematical parity regression; no Android UI or legacy parser. */
public final class V46SolverAndCompatibilityTest {
    private static int assertions;
    private static void check(boolean condition,String detail){assertions++;if(!condition)throw new AssertionError(detail);}
    private static void near(double actual,double expected,double tolerance,String detail){check(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,detail+": "+actual+" expected "+expected);}
    public static void main(String[] args){
        Map<String,Complex> registers=new HashMap<>();
        registers.put("b",Complex.real(4));
        EquationSolver.Result quadratic=EquationSolver.solve("x^2-B/2=0","x",1,Expression.Angle.DEG,registers,100);
        check(quadratic.converged,"CW manual quadratic example converges");
        near(quadratic.root,Math.sqrt(2),1e-8,"CW solver x²−B/2=0");
        near(quadratic.residual,0,1e-8,"CW L-R residual");
        check("x*y+C".equals(EquationSolver.normalizeImplicitVariables("xy+C")),"Adjacent variables have explicit AST product");
        check("sin(A)+x*y".equals(EquationSolver.normalizeImplicitVariables("sin(A)+xy")),"Function names remain intact");
        check("asin(A)+x*sin(A)".equals(EquationSolver.normalizeImplicitVariables("asin(A)+xsin(A)")),
            "Arc-sine name is preserved and xsin is a variable/function product");
        check("A*B*cos(60)".equals(EquationSolver.normalizeImplicitVariables("ABcos(60)")),
            "Adjacent registered variables before trigonometric function");
        check("abs(x)+acos(x)".equals(EquationSolver.normalizeImplicitVariables("abs(x)+acos(x)")),
            "Names that start with A stay protected functions");
        registers.put("y",Complex.real(2)); registers.put("c",Complex.real(-6));
        EquationSolver.Result implicit=EquationSolver.solve("xy+C","x",0,Expression.Angle.DEG,registers,100);
        check(implicit.converged,"Official CW implicit equality syntax converges");
        near(implicit.root,3,1e-8,"xy+C=0 where y=2,C=-6");
        near(implicit.residual,0,1e-8,"Implicit equation L-R");
        registers.put("a",Complex.real(30));
        EquationSolver.Result trig=EquationSolver.solve("x=sin(A)","x",0,Expression.Angle.DEG,registers,100);
        check(trig.converged,"Function syntax with named variable");
        near(trig.root,.5,1e-9,"CW sine with DEG variable");
        check(Arrays.equals(EquationSolver.variables("xy+C"),new String[]{"x","y","c"}),"CW full solve target list");
        check(Arrays.equals(EquationSolver.variables("sin(A)+x"),new String[]{"a","x"}),"Functions excluded from Solve Targets");
        for(String value:new String[]{"sin(30)","1/2+sqrt(9)","(2+3)^2","exp(0)+2"}){
            Complex viaCompat=Expression.eval(value,Expression.Angle.DEG);
            Complex viaAst=MathIOEvaluator.eval(MathIODocument.parse(value),Expression.Angle.DEG,
                Collections.emptyMap(),Collections.emptyMap());
            near(viaCompat.re,viaAst.re,1e-10,"Single-AST evaluation for "+value);
        }
        try{EquationSolver.solve("2=2=2","x",0,Expression.Angle.DEG,registers,100);throw new AssertionError("invalid equality accepted");}
        catch(IllegalArgumentException expected){assertions++;}
        try{EquationSolver.normalizeImplicitVariables(null);throw new AssertionError("null equation accepted");}
        catch(IllegalArgumentException expected){assertions++;}
        System.out.println("PASS: "+assertions+" v4.6 AST, CW Solver and manual-example assertions");
    }
}
