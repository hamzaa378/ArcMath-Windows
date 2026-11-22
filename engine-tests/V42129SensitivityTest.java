import com.novacalc.app.math.*;
import java.util.Collections;

public final class V42129SensitivityTest {
    static int count=0;
    static void ok(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
    static void near(double actual,double expected,double error,String message){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=error,
            message+" expected "+expected+" actual "+actual);
    }
    static void reject(Runnable fn,String message){
        try{fn.run();throw new AssertionError(message+" accepted");}
        catch(IllegalArgumentException valid){count++;}
    }
    public static void main(String[] ignored){
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2");
        AdvancedSensitivityLab.Report result=AdvancedSensitivityLab.analyze(graph,0,2,.1,2000);
        near(result.central,4,1e-12,"central x squared");
        near(result.derivative,4,1e-5,"finite-difference slope");
        near(result.linearSigma,.4,1e-5,"linear error propagation");
        near(result.mean,4.01,.03,"quadratic curvature correction");
        near(result.standardDeviation,.4,.04,"sample spread");
        ok(result.lower95<result.median&&result.median<result.upper95,"ordered quantiles");
        ok(result.sampleCount==2000,"bounded sample count");
        ok(result.readable().contains("NOT a confidence interval"),"statistical interpretation disclosed");
        ok(result.csv().split("\n").length==2001,"all 2000 samples exported");
        AdvancedSensitivityLab.Report repeat=AdvancedSensitivityLab.analyze(graph,0,2,.1,2000);
        ok(repeat.csv().equals(result.csv()),"fixed seed produces identical CSV");
        double[] samples=result.outputSamples();samples[0]=Double.NaN;
        ok(Double.isFinite(result.outputSamples()[0]),"samples defensively copied");
        graph.add("2*x+5");
        AdvancedSensitivityLab.Report linear=AdvancedSensitivityLab.analyze(graph,1,-3,.25,1000);
        near(linear.central,-1,1e-10,"affine function center");
        near(linear.derivative,2,1e-7,"affine derivative");
        near(linear.linearSigma,.5,1e-7,"affine propagated standard deviation");
        near(linear.mean,-1,1e-10,"antithetic samples preserve linear mean");
        near(linear.standardDeviation,.5,.06,"affine normal standard deviation");
        ok(graph.formulas().size()==2&&graph.formulas().get(0).equals("x^2"),"read only graph");
        reject(()->AdvancedSensitivityLab.analyze(null,0,0,.1,200),"null graph");
        reject(()->AdvancedSensitivityLab.analyze(graph,2,0,.1,200),"function out of range");
        reject(()->AdvancedSensitivityLab.analyze(graph,0,0,0,200),"zero sigma");
        reject(()->AdvancedSensitivityLab.analyze(graph,0,0,-1,200),"negative sigma");
        reject(()->AdvancedSensitivityLab.analyze(graph,0,Double.NaN,.1,200),"nonfinite x");
        reject(()->AdvancedSensitivityLab.analyze(graph,0,0,Double.POSITIVE_INFINITY,200),"infinite sigma");
        reject(()->AdvancedSensitivityLab.analyze(graph,0,0,.1,199),"odd samples");
        reject(()->AdvancedSensitivityLab.analyze(graph,0,0,.1,4002),"too many samples");
        graph.add("sqrt(x)");
        reject(()->AdvancedSensitivityLab.analyze(graph,2,0,.5,1000),"domain gap correctly rejected");
        graph.add("1/x");
        reject(()->AdvancedSensitivityLab.analyze(graph,3,0,.1,1000),"pole at nominal x");
        System.out.println("PASS: "+count+" v4.21.29 sensitivity, normal propagation, reproducibility and domain assertions");
    }
}
