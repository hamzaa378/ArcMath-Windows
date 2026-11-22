import com.novacalc.app.math.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class V42130CorrelatedUncertaintyTest {
    static int checks;
    static void ok(boolean pass,String reason){checks++;if(!pass)throw new AssertionError(reason);}
    static void near(double value,double target,double tol,String reason){
        ok(Double.isFinite(value)&&Math.abs(value-target)<=tol,reason+": "+value+" expected "+target);
    }
    static void reject(Runnable action,String reason){
        try{action.run();throw new AssertionError("Accepted invalid "+reason);}catch(IllegalArgumentException expected){checks++;}
    }
    static AdvancedCorrelatedUncertainty.Report run(String expression,double rho){
        return AdvancedCorrelatedUncertainty.analyze(expression,Expression.Angle.RAD,
            Collections.emptyMap(),1,2,.1,.2,rho,2000);
    }
    public static void main(String[] ignored){
        AdvancedCorrelatedUncertainty.Report independent=run("x+2*y",0);
        near(independent.central,5,1e-10,"nominal value");
        near(independent.dx,1,1e-7,"partial dx");
        near(independent.dy,2,1e-7,"partial dy");
        near(independent.linearSigma,Math.hypot(.1,.4),1e-7,"independent error propagation");
        near(independent.mean,5,1e-10,"antithetic affine mean");
        near(independent.standardDeviation,Math.hypot(.1,.4),.035,"sample sd");
        near(independent.sampledCorrelation,0,.065,"independent sample correlation");
        ok(independent.sampleCount==2000,"full samples");
        ok(independent.csv().split("\n").length==2001,"full CSV");
        ok(independent.readable().contains("NOT a confidence interval"),"valid inference disclaimer");
        ok(independent.csv().equals(run("x+2*y",0).csv()),"seed determinism");
        double[] copy=independent.outputSamples();copy[0]=Double.NaN;
        ok(Double.isFinite(independent.outputSamples()[0]),"defensive sample copy");
        AdvancedCorrelatedUncertainty.Report pos=run("x+2*y",.8),neg=run("x+2*y",-.8);
        near(pos.linearSigma,Math.sqrt(.01+.16+.064),1e-7,"positive covariance");
        near(neg.linearSigma,Math.sqrt(.01+.16-.064),1e-7,"negative covariance");
        ok(pos.linearSigma>independent.linearSigma&&independent.linearSigma>neg.linearSigma,
            "covariance affects spread direction");
        near(pos.sampledCorrelation,.8,.045,"positive sample rho");
        near(neg.sampledCorrelation,-.8,.045,"negative sample rho");
        near(pos.standardDeviation,pos.linearSigma,.035,"observed correlated spread positive");
        near(neg.standardDeviation,neg.linearSigma,.035,"observed correlated spread negative");
        AdvancedCorrelatedUncertainty.Report nonlinear=run("x*x+y*y",.4);
        near(nonlinear.dx,2,1e-5,"nonlinear partial x");
        near(nonlinear.dy,4,1e-5,"nonlinear partial y");
        ok(nonlinear.mean>nonlinear.central,"nonlinear convexity increases mean");
        ok(nonlinear.lower95<nonlinear.median&&nonlinear.median<nonlinear.upper95,
            "ordered output quantiles");
        Map<String,Complex> variables=new HashMap<>();variables.put("x",Complex.real(500));
        variables.put("y",Complex.real(400));
        AdvancedCorrelatedUncertainty.analyze("x+y",Expression.Angle.DEG,variables,1,2,.1,.2,0,200);
        ok(variables.get("x").re==500&&variables.get("y").re==400,"caller variables preserved");
        reject(()->run("sqrt(x-y)",0),"domain restrictions");
        reject(()->run("1/(x-1)",0),"singularity at nominal center");
        reject(()->run("sqrt(x)+sqrt(y-2)",0),"axis domain probing");
        reject(()->run("abs(x-1)",0),"nonsmooth nominal point");
        reject(()->run("",0),"empty expression");
        reject(()->run("random(x)",0),"stochastic formula");
        reject(()->run("x=y",0),"equality formula");
        reject(()->run("x+y",1),"degenerate positive rho");
        reject(()->run("x+y",-1),"degenerate negative rho");
        reject(()->AdvancedCorrelatedUncertainty.analyze("x+y",Expression.Angle.RAD,null,1,2,0,.2,0,200),"zero sigma");
        reject(()->AdvancedCorrelatedUncertainty.analyze("x+y",Expression.Angle.RAD,null,1,2,.1,Double.NaN,0,200),"nan sigma");
        reject(()->AdvancedCorrelatedUncertainty.analyze("x+y",Expression.Angle.RAD,null,1,2,.1,.2,Double.NaN,200),"nan rho");
        reject(()->AdvancedCorrelatedUncertainty.analyze("x+y",Expression.Angle.RAD,null,1,2,.1,.2,.5,199),"odd count");
        reject(()->AdvancedCorrelatedUncertainty.analyze("x+y",Expression.Angle.RAD,null,1,2,.1,.2,.5,4002),"oversized count");
        System.out.println("PASS: "+checks+" v4.21.30 correlated propagation, domain, input validation, reproducibility assertions");
    }
}
