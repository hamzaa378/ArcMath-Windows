import com.novacalc.app.math.*;
import java.util.*;

/** Boundary/invalid-input checks retained alongside the ordinary example tests. */
public final class V4181InvalidBoundaryTest {
    static int count;
    static void ok(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
    static void close(double a,double b,double eps,String message){ok(Double.isFinite(a)&&Math.abs(a-b)<=eps,message+" actual "+a);}
    static void fails(Runnable code,String message){
        try{code.run();throw new AssertionError("Accepted invalid case: "+message);}
        catch(IllegalArgumentException|ArithmeticException expected){count++;}
    }
    public static void main(String[] args){
        close(ProbabilityMath.binomial(10,0,0),1,0,"Binomial zero-probability at k=0");
        close(ProbabilityMath.binomial(10,10,1),1,0,"Binomial unit-probability at k=n");
        close(ProbabilityMath.binomial(10,5,0),0,0,"Impossible binomial k when p=0");
        close(ProbabilityMath.poisson(0,0),1,0,"Poisson zero mean k=0");
        close(ProbabilityMath.poisson(2,0),0,0,"Poisson zero mean k>0");
        close(ProbabilityMath.binomialCdf(4,4,.3),1,0,"Binomial CDF at upper boundary");
        fails(()->ProbabilityMath.binomial(5,2,1.00001),"binomial p greater than 1");
        fails(()->ProbabilityMath.binomial(-1,0,.5),"negative binomial N");
        fails(()->ProbabilityMath.binomial(5,6,.5),"binomial x>N");
        fails(()->ProbabilityMath.binomial(5,2,Double.NaN),"NaN probability");
        fails(()->ProbabilityMath.poisson(3,-.01),"negative Poisson lambda");
        fails(()->ProbabilityMath.poisson(0,701),"Poisson lambda exceeds implementation limit");
        fails(()->CWMath.normalPdf(2,0,0),"normal standard deviation zero");
        fails(()->CWMath.normalCdf(2,-2,0,1),"normal CDF reversed boundaries");
        fails(()->CWMath.inverseNormal(-.01,0,1),"inverse normal negative area");
        fails(()->CWMath.inverseNormal(1.01,0,1),"inverse normal area beyond 1");
        fails(()->BaseNMath.parseWord("102",BaseNMath.Base.BIN),"invalid binary digit");
        fails(()->BaseNMath.parseWord("100000000",BaseNMath.Base.HEX),"hex overflow 32-bit");
        fails(()->BaseNMath.eval("100 / 0",BaseNMath.Base.DEC),"base-N division by zero");
        fails(()->new DisplayFormat(DisplayFormat.Mode.FIX,10),"FIX 10 is outside physical CW range");
        ok(new DisplayFormat(DisplayFormat.Mode.SCI,10).digits()==10,"SCI 10 remains valid");
        ok(BaseNMath.parseWord("-2147483648",BaseNMath.Base.DEC)==Integer.MIN_VALUE,
                "32-bit signed minimum is valid decimal Base-N");
        fails(()->SheetMath.address(null),"Null spreadsheet cell address");
        fails(()->SheetMath.address("F1"),"Spreadsheet invalid column");
        fails(()->SheetMath.address("A46"),"Spreadsheet beyond row 45");
        fails(()->SheetMath.address("A0"),"Spreadsheet zero row");
        SheetMath s=new SheetMath();s.put("A1","1");
        fails(()->s.put("A1","="+"1".repeat(50)),"oversized spreadsheet entry");
        close(s.evaluate("A1"),1,0,"Failed edit retains previous cell value");
        fails(()->MatrixMath.inverse(new double[][]{{1,2},{2,4}}),"singular matrix inverse");
        fails(()->MatrixMath.multiply(new double[][]{{1,2}},new double[][]{{1,2}}),"matrix size mismatch");
        fails(()->MatrixMath.add(new double[][]{{1,2}},new double[][]{{1},{2}}),"matrix shape mismatch");
        fails(()->VectorMath.unit(new double[]{0,0,0}),"zero vector normalization");
        fails(()->VectorMath.cross(new double[]{1,2},new double[]{2,3}),"2D cross product");
        fails(()->VectorMath.angle(new double[]{0,0},new double[]{1,0}),"undefined angle with zero vector");
        fails(()->EquationSolver.solve("x=1=2","x",0,Expression.Angle.DEG,new HashMap<>(),20),
                "multiple equals signs in Solver");
        EquationSolver.Result noRoot=EquationSolver.solve("x^2+1=0","x",1,Expression.Angle.DEG,new HashMap<>(),60);
        ok(!noRoot.converged,"solver must not invent a real root");
        System.out.println("PASS: "+count+" v4.18.1 invalid and boundary assertions");
    }
}
