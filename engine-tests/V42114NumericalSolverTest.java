import com.novacalc.app.math.*;
import java.util.*;

public final class V42114NumericalSolverTest {
    private static int assertions;
    static void yes(boolean value,String message){assertions++;if(!value)throw new AssertionError(message);}
    static void near(double a,double b,double tolerance,String message){yes(Double.isFinite(a)&&Math.abs(a-b)<=tolerance,message+" actual="+a+" expected="+b);}
    static void bad(Runnable r,String message){boolean thrown=false;try{r.run();}catch(RuntimeException expected){thrown=true;}yes(thrown,message);}
    public static void main(String[] args){
        Map<String,Complex> vars=new HashMap<>();
        AdvancedNumericalSolver.Point p=AdvancedNumericalSolver.solve2("x^2+y^2-25","y-x",3,3,Expression.Angle.RAD,vars);
        near(p.x,Math.sqrt(12.5),1e-7,"circle/diagonal root x");
        near(p.y,p.x,1e-7,"circle/diagonal root y");
        yes(p.iterations>=1&&p.iterations<48,"bounded convergence iterations");
        AdvancedNumericalSolver.Point linear=AdvancedNumericalSolver.solve2("x+y-5","x-y-1",1,1,Expression.Angle.RAD,vars);
        near(linear.x,3,1e-10,"linear system x");near(linear.y,2,1e-10,"linear system y");
        bad(()->AdvancedNumericalSolver.solve2("x+y-1","2*x+2*y-3",0,0,Expression.Angle.RAD,vars),"singular/inconsistent Jacobian rejected");
        bad(()->AdvancedNumericalSolver.solve2("sqrt(x)-1","y-1",-2,0,Expression.Angle.RAD,vars),"out-of-domain initial point rejected");
        AdvancedNumericalSolver.OdeTable exponential=AdvancedNumericalSolver.solveOde("y",0,1,1,60,Expression.Angle.RAD,vars);
        String[] rows=exponential.csv().trim().split("\\n");
        yes(rows.length==62,"ODE includes header and endpoint");
        String[] last=rows[rows.length-1].split(",");
        near(Double.parseDouble(last[0]),1,1e-12,"ODE final time");
        near(Double.parseDouble(last[1]),Math.E,1e-8,"ODE RK4 exponential accuracy");
        yes(exponential.readable().contains("Final y"),"ODE readable summary");
        AdvancedNumericalSolver.OdeTable backwards=AdvancedNumericalSolver.solveOde("x",1,0,0,40,Expression.Angle.RAD,vars);
        String[] back=backwards.csv().trim().split("\\n");
        near(Double.parseDouble(back[back.length-1].split(",")[1]),-.5,1e-10,"ODE reverse integration");
        vars.put("a",Complex.real(2));
        AdvancedNumericalSolver.OdeTable scoped=AdvancedNumericalSolver.solveOde("a*x",0,0,1,30,Expression.Angle.RAD,vars);
        String[] scope=scoped.csv().trim().split("\\n");
        near(Double.parseDouble(scope[scope.length-1].split(",")[1]),1,1e-10,"ODE honors scoped variables");
        yes(vars.size()==1&&vars.get("a").re==2,"numerical analysis never modifies memory");
        bad(()->AdvancedNumericalSolver.solveOde("y",0,1,1,4000,Expression.Angle.RAD,vars),"bounded ODE steps");
        bad(()->AdvancedNumericalSolver.solveOde("y",0,1,0,10,Expression.Angle.RAD,vars),"zero interval invalid");
        bad(()->AdvancedNumericalSolver.solveOde("1/(x-0.5)",0,0,1,80,Expression.Angle.RAD,vars),"ODE pole rejected");
        bad(()->AdvancedNumericalSolver.solve2("x=y","y",0,0,Expression.Angle.RAD,vars),"no equation sign accepted");
        System.out.println("PASS: "+assertions+" v4.21.14 nonlinear systems, RK4 ODE, bounded execution and domain isolation assertions");
    }
}
