import com.novacalc.app.math.*;
import java.util.*;
public final class V42133HigherMathematicsTest {
    static int checks;
    static void yes(boolean c,String detail){checks++;if(!c)throw new AssertionError(detail);}
    static void near(double a,double b,double tolerance,String detail){
        yes(Double.isFinite(a)&&Math.abs(a-b)<=tolerance,detail+" expected="+b+" got="+a);
    }
    static void rejected(Runnable f,String detail){
        try{f.run();throw new AssertionError(detail+" unexpectedly accepted");}
        catch(IllegalArgumentException correct){checks++;}
    }
    public static void main(String[] a){
        Map<String,Complex> vars=new HashMap<>();vars.put("x",Complex.real(999));vars.put("y",Complex.real(999));
        var d=AdvancedMultivariableCalculus.derivatives("x^2+2*y^2",Expression.Angle.RAD,vars,0,0);
        near(d.value,0,1e-12,"value");near(d.fx,0,1e-9,"df_dx");near(d.fy,0,1e-9,"df_dy");
        near(d.fxx,2,1e-6,"dxx");near(d.fyy,4,1e-6,"dyy");near(d.fxy,0,1e-7,"dxy");
        near(d.determinant,8,1e-5,"Hessian determinant");
        yes(d.classification.startsWith("Local minimum"),"quadratic minimum");
        var max=AdvancedMultivariableCalculus.derivatives("-x^2-y^2",Expression.Angle.RAD,vars,0,0);
        yes(max.classification.startsWith("Local maximum"),"quadratic maximum");
        var saddle=AdvancedMultivariableCalculus.derivatives("x*y",Expression.Angle.RAD,vars,0,0);
        near(saddle.fxy,1,1e-7,"mixed partial");yes(saddle.classification.startsWith("Saddle"),"saddle");
        var regular=AdvancedMultivariableCalculus.derivatives("x^2+3*y",Expression.Angle.RAD,vars,2,3);
        near(regular.value,13,1e-10,"off-origin value");near(regular.fx,4,1e-8,"off-origin dx");
        near(regular.fy,3,1e-8,"off-origin dy");yes(regular.classification.equals("Not stationary"),"nonstationary");
        yes(regular.csv().startsWith("x,y,f,"),"CSV schema");
        yes(d.readable().contains("numerical estimates"),"uncertainty statement");
        var minimum=AdvancedMultivariableCalculus.localMinimum("(x-3)^2+2*(y+1)^2",Expression.Angle.RAD,vars,-2,4);
        near(minimum.solution.x,3,2e-5,"Newton x");near(minimum.solution.y,-1,2e-5,"Newton y");
        yes(minimum.iterations>=1&&minimum.iterations<=32,"Newton iterations bounded");
        yes(minimum.readable().contains("global minimum"),"local-only guarantee");
        near(vars.get("x").re,999,0,"caller X untouched");near(vars.get("y").re,999,0,"caller Y untouched");
        rejected(()->AdvancedMultivariableCalculus.derivatives("sqrt(x)",Expression.Angle.RAD,vars,-1,0),"domain");
        rejected(()->AdvancedMultivariableCalculus.derivatives("1/x",Expression.Angle.RAD,vars,0,0),"pole");
        rejected(()->AdvancedMultivariableCalculus.derivatives("abs(x)",Expression.Angle.RAD,vars,0,0),"nonsmooth cusp");
        rejected(()->AdvancedMultivariableCalculus.derivatives("ran#",Expression.Angle.RAD,vars,1,1),"random source");
        rejected(()->AdvancedMultivariableCalculus.derivatives("x=y",Expression.Angle.RAD,vars,1,1),"equation rejected");
        rejected(()->AdvancedMultivariableCalculus.derivatives("x+y",Expression.Angle.RAD,vars,Double.NaN,1),"NaN coordinate");
        rejected(()->AdvancedMultivariableCalculus.localMinimum("x^2-y^2",Expression.Angle.RAD,vars,1,1),"saddle rejected as minimum");
        rejected(()->AdvancedMultivariableCalculus.localMinimum("-x^2-y^2",Expression.Angle.RAD,vars,1,1),"maximum rejected as minimum");
        double[][] design={{1,0},{1,1},{1,2},{1,3}};
        double[] response={1,3,5,7};
        var fit=AdvancedNumericalLinearAlgebra.leastSquares(design,response);
        near(fit.coefficients[0],1,1e-10,"QR intercept");near(fit.coefficients[1],2,1e-10,"QR slope");
        near(fit.residualNorm,0,1e-10,"QR residual");near(fit.rSquared,1,1e-12,"QR r squared");
        yes(fit.csv().contains("coefficient,value"),"QR CSV");
        near(design[0][0],1,0,"design unchanged");near(response[3],7,0,"response unchanged");
        fit.coefficients[0]=999;var fit2=AdvancedNumericalLinearAlgebra.leastSquares(design,response);
        near(fit2.coefficients[0],1,1e-10,"fit independently computed");
        var fit3=AdvancedNumericalLinearAlgebra.leastSquares(new double[][]{{1,0},{1,1},{1,2}},new double[]{1.2,2.8,5.2});
        yes(fit3.residualNorm>0&&fit3.rSquared<1,"noisy least squares");
        var constant=AdvancedNumericalLinearAlgebra.leastSquares(new double[][]{{1,0},{1,1},{1,2}},new double[]{4,4,4});
        yes(Double.isNaN(constant.rSquared),"undefined R2 on constant target");
        rejected(()->AdvancedNumericalLinearAlgebra.leastSquares(new double[][]{{1,2},{2,4},{3,6}},new double[]{1,2,3}),"rank deficiency");
        rejected(()->AdvancedNumericalLinearAlgebra.leastSquares(new double[][]{{1,2},{3,4}},new double[]{1}),"target length");
        rejected(()->AdvancedNumericalLinearAlgebra.leastSquares(new double[][]{{1,2},{3,4}},new double[]{1,Double.POSITIVE_INFINITY}),"nonfinite target");
        rejected(()->AdvancedNumericalLinearAlgebra.parseMatrix("1,2;3"),"ragged matrix");
        rejected(()->AdvancedNumericalLinearAlgebra.parseMatrix("1,NaN;3,4"),"nonfinite matrix");
        rejected(()->AdvancedNumericalLinearAlgebra.parseVector("1;bad"),"malformed vector");
        yes(AdvancedNumericalLinearAlgebra.parseMatrix("1, 2; 3,4").length==2,"matrix entry parse");
        yes(AdvancedNumericalLinearAlgebra.parseVector("1 2 3").length==3,"vector entry parse");
        var eigen=AdvancedNumericalLinearAlgebra.symmetricEigen(new double[][]{{2,1},{1,2}});
        near(eigen.values[0],1,1e-10,"first eigenvalue");near(eigen.values[1],3,1e-10,"second eigenvalue");
        near(eigen.maxResidual,0,1e-10,"eigen residual");
        near(Math.hypot(eigen.vectors[0][0],eigen.vectors[1][0]),1,1e-12,"eigenvector unit norm");
        near(eigen.vectors[0][0]*eigen.vectors[0][1]+eigen.vectors[1][0]*eigen.vectors[1][1],0,1e-12,"orthogonality");
        var diagonal=AdvancedNumericalLinearAlgebra.symmetricEigen(new double[][]{{5,0,0},{0,-1,0},{0,0,2}});
        near(diagonal.values[0],-1,1e-12,"sorted -1");near(diagonal.values[1],2,1e-12,"sorted 2");
        near(diagonal.values[2],5,1e-12,"sorted 5");
        var repeated=AdvancedNumericalLinearAlgebra.symmetricEigen(new double[][]{{3,0},{0,3}});
        near(repeated.values[0],3,1e-12,"repeated eigenvalue");
        var zero=AdvancedNumericalLinearAlgebra.symmetricEigen(new double[][]{{0,0},{0,0}});
        near(zero.maxResidual,0,0,"zero matrix");
        rejected(()->AdvancedNumericalLinearAlgebra.symmetricEigen(new double[][]{{1,2},{3,4}}),"nonsymmetric");
        rejected(()->AdvancedNumericalLinearAlgebra.symmetricEigen(new double[][]{{1,2,3},{2,4,5}}),"nonsquare");
        yes(eigen.csv().startsWith("eigenvalue_index,eigenvalue"),"eigen CSV schema");
        System.out.println("PASS: "+checks+" v4.21.33 calculus, Newton, Householder QR, Jacobi eigen, safety and isolation assertions");
    }
}
