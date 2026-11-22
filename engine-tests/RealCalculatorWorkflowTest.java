import com.novacalc.app.math.*;
import java.util.*;

/** JVM tests for physical-style coefficient grids, profiles and matrix/vector calculations. */
public final class RealCalculatorWorkflowTest {
    static int checks=0;
    static void ok(boolean condition,String label){checks++;if(!condition)throw new AssertionError(label);}
    static void close(double actual,double expected,String label){ok(Math.abs(actual-expected)<1e-8,label+": expected "+expected+" got "+actual);}
    static void fails(Runnable r,String label){boolean thrown=false;try{r.run();}catch(IllegalArgumentException|ArithmeticException ex){thrown=true;}ok(thrown,label);}
    static double num(String s){return Expression.eval(s,Expression.Angle.DEG).re;}
    public static void main(String[] args){
        String[] heads={"a","b","c","d","e","f","g","h","k"};
        CalculatorGrid poly=new CalculatorGrid(1,heads);
        ok(poly.columns==9,"degree 8 has 9 coefficient cells");
        ok(poly.rows==1,"polynomial editor has one row");
        close(poly.values(RealCalculatorWorkflowTest::num)[0][0],0,"empty coefficients start at zero");
        poly.insert("1");ok(poly.editing(),"typing new value");ok(poly.advance()==false,"advance after first coefficient");
        close(poly.values(RealCalculatorWorkflowTest::num)[0][0],1,"coefficient committed");
        ok(poly.column()==1,"advance into b");ok(poly.firstVisibleColumn(4)==0,"first four coefficients visible");
        poly.select(0,4);ok(poly.firstVisibleColumn(4)==3,"next coefficient scrolls");
        poly.select(0,8);ok(poly.firstVisibleColumn(4)==5,"last nine coefficients visible");
        poly.insert("-1");ok(poly.advance(),"last coefficient completes editor");
        close(poly.values(RealCalculatorWorkflowTest::num)[0][8],-1,"last coefficient saved");
        fails(()->poly.select(0,9),"out of range rejected");
        fails(()->poly.firstVisibleColumn(0),"invalid viewport rejected");
        poly.select(0,0);poly.insert("7");poly.delete();poly.insert("8");
        close(poly.values(RealCalculatorWorkflowTest::num)[0][0],8,"editing and deleting digits");
        poly.clearCell();close(poly.values(RealCalculatorWorkflowTest::num)[0][0],0,"clear current cell");
        poly.set(0,0,"3+4");close(poly.values(RealCalculatorWorkflowTest::num)[0][0],7,"coefficient arithmetic evaluated");
        poly.clearAll();ok(poly.row()==0&&poly.column()==0,"clear all resets cursor");
        for(double[] row:poly.values(RealCalculatorWorkflowTest::num))for(double v:row)close(v,0,"clear all value");
        CalculatorGrid mat=new CalculatorGrid(4,"C1","C2","C3","C4");
        double[][] data={{1,2,3,4},{2,1,0,0},{3,0,1,0},{4,0,0,1}};
        mat.load(data);ok(mat.rows==4&&mat.columns==4,"CW 4x4 grid supported");
        for(int r=0;r<4;r++)for(int c=0;c<4;c++)close(mat.values(RealCalculatorWorkflowTest::num)[r][c],data[r][c],"grid retains matrix cell");
        mat.select(3,3);mat.insert("-2");close(mat.values(RealCalculatorWorkflowTest::num)[3][3],-2,"last 4x4 cell editing");
        mat.move("LEFT");ok(mat.column()==2,"grid left navigation");mat.move("UP");ok(mat.row()==2,"grid up navigation");
        mat.move("DOWN");ok(mat.row()==3,"grid down navigation");mat.move("RIGHT");ok(mat.column()==3,"grid right navigation");
        fails(()->new CalculatorGrid(4,"a","b","c","d","e","f","g","h","i","j"),"reject overwide grid");
        fails(()->new CalculatorGrid(5,"a"),"reject excessive rows");
        String serialized=SavedValues.stringify(data);double[][] recovered=SavedValues.matrix(serialized);
        for(int r=0;r<4;r++)for(int c=0;c<4;c++)close(recovered[r][c],data[r][c],"4x4 MatD storage roundtrip");
        Map<String,double[][]> regs=new HashMap<>();
        regs.put("MatA",new double[][]{{1,2},{3,4}});
        regs.put("MatB",new double[][]{{2,0},{0,2}});
        regs.put("MatD",data);
        double[][] sum=(double[][])MatrixExpression.evaluate("MatA+MatB",regs);
        close(sum[0][0],3,"matrix expression plus");close(sum[1][1],6,"matrix expression plus second cell");
        double[][] prod=(double[][])MatrixExpression.evaluate("MatA*MatB",regs);
        close(prod[0][1],4,"matrix expression multiplication");
        close((double)MatrixExpression.evaluate("det(MatA)",regs),-2,"matrix expression determinant");
        close((double)MatrixExpression.evaluate("trace(MatA)",regs),5,"matrix expression trace");
        close((double)MatrixExpression.evaluate("rank(MatD)",regs),4,"matrix expression rank");
        double[][] inv=(double[][])MatrixExpression.evaluate("MatA^(-1)",regs);
        close(inv[0][0],-2,"inverse first entry");close(inv[1][1],-.5,"inverse last entry");
        double[][] transpose=(double[][])MatrixExpression.evaluate("transpose(MatA)",regs);
        close(transpose[0][1],3,"transpose element");
        double[][] squared=(double[][])MatrixExpression.evaluate("MatA^2",regs);
        close(squared[0][0],7,"matrix exponent");
        double[][] id=(double[][])MatrixExpression.evaluate("identity(4)",regs);
        close(id[3][3],1,"4x4 identity");close(id[0][3],0,"identity off diagonal");
        fails(()->MatrixExpression.evaluate("MatC+MatB",regs),"undefined register blocked");
        fails(()->MatrixExpression.evaluate("MatA+MatD",regs),"incompatible dimensions blocked");
        double[] a={1,2,3},b={4,5,6};close(VectorMath.dot(a,b),32,"vector dot");
        double[] cross=VectorMath.cross(a,b);close(cross[0],-3,"vector cross x");close(cross[1],6,"vector cross y");
        close(cross[2],-3,"vector cross z");close(VectorMath.magnitude(a),Math.sqrt(14),"vector magnitude");
        close(VectorMath.add(a,b)[1],7,"vector addition");close(VectorMath.subtract(b,a)[1],3,"vector subtraction");
        close(VectorMath.scale(a,-2)[2],-6,"vector scalar");
        close(VectorMath.magnitude(VectorMath.unit(a)),1,"unit vector normalization");
        close(VectorMath.angle(new double[]{1,0},new double[]{0,1}),Math.PI/2,"vector right angle");
        fails(()->VectorMath.cross(new double[]{1,2},new double[]{3,4}),"2D cross invalid");
        double[][] lhs={{1,0,0,0},{0,1,0,0},{0,0,1,0},{0,0,0,1}};
        EquationMath.Solution four=EquationMath.solve(lhs,new double[]{1,2,3,4});
        ok(four.type==EquationMath.Solution.Type.UNIQUE,"CW 4 unknown solution kind");
        for(int i=0;i<4;i++)close(four.values[i],i+1,"CW 4 unknown result");
        Complex[] roots=PolynomialMath.roots(new double[]{1,0,0,0,0,0,0,0,-1});
        ok(roots.length==8,"degree-8 roots produced");
        for(Complex z:roots){ok(z.finite(),"polynomial root finite");
            close(Math.pow(Math.hypot(z.re,z.im),8),1,"degree eight unit-magnitude root");}
        System.out.println("PASS: "+checks+" calculator-grid, matrix/vector, editor and equation parity checks");
    }
}
