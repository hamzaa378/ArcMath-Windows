import com.novacalc.app.math.*;
import java.util.*;

/** Regression tests for v1.1 features. No Android or external libraries required. */
public final class FeatureRegressionTest {
    private static int count;
    private static void ok(String name,boolean value){count++;if(!value)throw new AssertionError(name);}
    private static void near(String name,double actual,double expected,double tol){ok(name,Double.isFinite(actual)&&Math.abs(actual-expected)<=tol*Math.max(1,Math.abs(expected)));}
    private static void fail(String name,Runnable op){count++;try{op.run();throw new AssertionError(name+" was accepted");}catch(AssertionError e){throw e;}catch(RuntimeException expected){}}
    public static void main(String[] args){
        DisplayFormat fmt=new DisplayFormat();
        ok("default NORM1",fmt.mode()==DisplayFormat.Mode.NORM1);
        fmt.set(DisplayFormat.Mode.FIX,4);ok("FIX persistent style",fmt.format(Math.PI).equals("3.1416"));
        fmt.set(DisplayFormat.Mode.FIX,0);ok("FIX zero places",fmt.format(3.7).equals("4"));
        fmt.set(DisplayFormat.Mode.SCI,3);ok("SCI digits",fmt.format(1234).equals("1.23E+03"));
        fmt.set(DisplayFormat.Mode.NORM2,3);ok("NORM2 small",!fmt.format(0.0001).contains("E"));
        fmt.set(DisplayFormat.Mode.NORM1,3);ok("NORM1 tiny",fmt.format(0.0001).contains("E"));
        ok("complex format",fmt.complex(new Complex(2,-3)).contains("−"));
        fail("bad SCI digits",()->fmt.set(DisplayFormat.Mode.SCI,0));
        fail("bad FIX digits",()->fmt.set(DisplayFormat.Mode.FIX,11));
        near("polar input deg real",Expression.eval("2∠30",Expression.Angle.DEG).re,Math.sqrt(3),1e-12);
        near("polar input deg imaginary",Expression.eval("2∠30",Expression.Angle.DEG).im,1,1e-12);
        near("polar input rad",Expression.eval("2∠(π/2)",Expression.Angle.RAD).im,2,1e-12);
        near("pol(r,angle)",Expression.eval("pol(2,30)",Expression.Angle.DEG).re,Math.sqrt(3),1e-12);
        near("rect(x,y)",Expression.eval("rect(3,4)",Expression.Angle.DEG).im,4,1e-12);
        near("angledeg in RAD",Expression.eval("sin(angledeg(30))",Expression.Angle.RAD).re,0.5,1e-12);
        near("degree postfix RAD",Expression.eval("sin(30°)",Expression.Angle.RAD).re,0.5,1e-12);
        near("anglegrad in DEG",Expression.eval("sin(anglegrad(100))",Expression.Angle.DEG).re,1,1e-12);
        fail("negative polar radius",()->Expression.eval("(-1)∠30",Expression.Angle.DEG));
        Complex[] commands=Expression.evalStatements("2+3 : ans*2 : ans+1",Expression.Angle.DEG,new HashMap<>());
        ok("3 statements",commands.length==3);
        near("first statement",commands[0].re,5,1e-12);
        near("statement Ans chaining",commands[2].re,11,1e-12);
        fail("empty statement",()->Expression.evalStatements("2::3",Expression.Angle.DEG,new HashMap<>()));
        fail("unbalanced parentheses",()->Expression.evalStatements("2:(3+4",Expression.Angle.DEG,new HashMap<>()));
        ok("BASE HEX arithmetic",BaseNMath.eval("FF+1",BaseNMath.Base.HEX)==256);
        ok("BASE binary arithmetic",BaseNMath.eval("1010+10",BaseNMath.Base.BIN)==12);
        ok("BASE octal arithmetic",BaseNMath.eval("77+1",BaseNMath.Base.OCT)==64);
        ok("BASE DEC arithmetic",BaseNMath.eval("12-5*2",BaseNMath.Base.DEC)==2);
        ok("BASE parentheses",BaseNMath.eval("(FF+1)*2",BaseNMath.Base.HEX)==512);
        ok("BASE and",BaseNMath.eval("FF AND F0",BaseNMath.Base.HEX)==240);
        ok("BASE or",BaseNMath.eval("F0 OR 0F",BaseNMath.Base.HEX)==255);
        ok("BASE xor",BaseNMath.eval("AA XOR FF",BaseNMath.Base.HEX)==85);
        ok("BASE not",BaseNMath.eval("NOT 0",BaseNMath.Base.HEX)==-1);
        ok("BASE shift",BaseNMath.eval("FF >> 4",BaseNMath.Base.HEX)==15);
        ok("BASE overflow wrap",BaseNMath.eval("FFFFFFFF+1",BaseNMath.Base.HEX)==0);
        ok("BASE signed hex -1",BaseNMath.display(-1,BaseNMath.Base.HEX).equals("FFFFFFFF"));
        fail("BASE invalid hex",()->BaseNMath.eval("FG",BaseNMath.Base.HEX));
        fail("BASE div by zero",()->BaseNMath.eval("F/0",BaseNMath.Base.HEX));
        fail("BASE overflow literal",()->BaseNMath.eval("100000000",BaseNMath.Base.HEX));
        double[][] mat=SavedValues.matrix("1,2;3,4");
        near("matrix parsed",mat[1][0],3,1e-12);
        near("matrix serialized roundtrip",SavedValues.matrix(SavedValues.stringify(mat))[1][1],4,1e-12);
        double[] vec=SavedValues.vector("3,4");
        near("vector serial roundtrip",SavedValues.vector(SavedValues.stringify(vec))[1],4,1e-12);
        fail("matrix ragged",()->SavedValues.matrix("1,2;3"));
        fail("matrix beyond 5",()->SavedValues.matrix("1;2;3;4;5;6"));
        fail("vector 4d",()->SavedValues.vector("1,2,3,4"));
        near("binomial 5,2,.5",ProbabilityMath.binomial(5,2,.5),0.3125,1e-11);
        near("binomial cdf 5,2,.5",ProbabilityMath.binomialCdf(5,2,.5),0.5,1e-11);
        near("binomial 0 p",ProbabilityMath.binomial(5,0,0),1,1e-12);
        near("binomial 1 p",ProbabilityMath.binomial(5,5,1),1,1e-12);
        near("binomial upper cdf",ProbabilityMath.binomialCdf(20,18,.5),0.9999799728393555,1e-11);
        near("poisson pmf",ProbabilityMath.poisson(2,3),0.22404180765538775,1e-11);
        near("poisson cdf",ProbabilityMath.poissonCdf(2,3),0.42319008112684364,1e-11);
        near("poisson lambda 0",ProbabilityMath.poisson(0,0),1,1e-12);
        fail("binomial invalid p",()->ProbabilityMath.binomial(4,2,1.5));
        fail("poisson invalid lambda",()->ProbabilityMath.poisson(2,900));
        for(int degree=5;degree<=8;degree++){
            double[] coeff=new double[degree+1];coeff[0]=1;coeff[degree]=-1;
            Complex[] roots=PolynomialMath.roots(coeff);
            ok("poly degree "+degree,roots.length==degree);
            for(Complex z:roots)near("degree "+degree+" root residual",z.pow(Complex.real(degree)).sub(Complex.ONE).abs(),0,1e-6);
        }
        fail("poly degree 9 cap",()->PolynomialMath.roots(1,0,0,0,0,0,0,0,0,-1));
        ok("exact sqrt 2",ExactQuadratic.roots(1,0,-2).contains("√2"));
        ok("exact quadratic rational",ExactQuadratic.roots(1,-3,2).contains("2"));
        ok("exact quadratic complex",ExactQuadratic.roots(1,0,1).contains("i"));
        ok("exact repeated roots",ExactQuadratic.roots(1,-2,1).contains("x₁ = x₂ = 1"));
        fail("exact non-integer coefficient",()->ExactQuadratic.roots(1.5,0,-2));
        System.out.println("PASS: "+count+" additional feature regression checks");
    }
}
