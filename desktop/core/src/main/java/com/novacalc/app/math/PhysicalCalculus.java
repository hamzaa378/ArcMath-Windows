package com.novacalc.app.math;

import java.util.function.DoubleUnaryOperator;

/** Bounded double-precision numerical algorithms for the physical profiles.
 * Uses the documented Gauss–Kronrod integration family, not proprietary
 * calculator firmware. Tolerance below floating-point resolution cannot be
 * certified; the explicit roundoff floor avoids infinite refinement. */
final class PhysicalCalculus {
    private PhysicalCalculus(){}
    // Published symmetric 15-point mathematical nodes/weights: https://netlib.org/quadpack/dqk15.f
    private static final double[] X={
        .9914553711208126,.9491079123427585,.8648644233597691,
        .7415311855993945,.5860872354676911,.4058451513773972,
        .2077849550078985,0
    };
    private static final double[] WK={
        .02293532201052922,.06309209262997855,.1047900103222502,
        .1406532597155259,.1690047266392679,.1903505780647854,
        .2044329400752989,.2094821410847278
    };
    private static final double[] WG={
        .1294849661688697,.2797053914892767,.3818300505051189,.4179591836734694
    };
    private static final int MAX_SAMPLES=100_000;
    private static final class Budget {
        final DoubleUnaryOperator fn;
        int n;
        Budget(DoubleUnaryOperator fn){this.fn=fn;}
        double at(double x){
            if(++n>MAX_SAMPLES)throw new ArithmeticException("Time Out");
            double v=fn.applyAsDouble(x);
            if(!Double.isFinite(v))throw new ArithmeticException("Non-finite sample");
            return v;
        }
    }
    private record Rule(double value,double error,double absolute){}
    private static Rule rule(Budget f,double a,double b){
        double center=.5*a+.5*b, half=.5*b-.5*a;
        double middle=f.at(center);
        double kronrod=WK[7]*middle, gauss=WG[3]*middle, absolute=WK[7]*Math.abs(middle);
        for(int i=0;i<7;i++){
            double x=half*X[i],left=f.at(center-x),right=f.at(center+x),pair=left+right;
            kronrod+=WK[i]*pair;absolute+=WK[i]*(Math.abs(left)+Math.abs(right));
            if((i&1)==1)gauss+=WG[(i-1)/2]*pair;
        }
        return new Rule(kronrod*half,Math.abs((kronrod-gauss)*half),absolute*Math.abs(half));
    }
    private static double integrate(Budget f,double a,double b,double tolerance,int depth){
        Rule r=rule(f,a,b);
        // The mathematical requested tolerance may be finer than binary64.
        // Use a local machine floor scaled by sampled integral magnitude.
        double floor=64*Math.ulp(Math.max(Double.MIN_NORMAL,r.absolute));
        if(r.error<=Math.max(tolerance,floor))return r.value;
        double mid=.5*a+.5*b;
        if(depth>=24||mid==a||mid==b)throw new ArithmeticException("Time Out");
        return integrate(f,a,mid,tolerance/2,depth+1)+integrate(f,mid,b,tolerance/2,depth+1);
    }
    static double integrate(DoubleUnaryOperator function,double a,double b,double tolerance){
        if(a==b)return 0;
        if(a>b)return -integrate(function,b,a,tolerance);
        Budget fn=new Budget(function);
        // A small fixed initial partition reduces the chance of periodic
        // aliasing without introducing endpoint evaluations.
        double sum=0,carry=0;
        for(int i=0;i<8;i++){
            double lo=i==0?a:a+(b-a)*(i/8.0),hi=i==7?b:a+(b-a)*((i+1)/8.0);
            double value=integrate(fn,lo,hi,tolerance/8,0);
            double y=value-carry,next=sum+y;carry=(next-sum)-y;sum=next;
        }
        return sum;
    }
    private record Difference(double value,double roundoff){}
    private static Difference central(DoubleUnaryOperator fn,double x,double h){
        double up=x+h,down=x-h;
        if(up==x||down==x)throw new ArithmeticException("Time Out");
        double left=fn.applyAsDouble(down),right=fn.applyAsDouble(up);
        double difference=(right-left)/(up-down);
        double floor=8*Math.ulp(Math.max(Math.abs(left),Math.abs(right)))/(up-down);
        return new Difference(difference,Math.abs(floor));
    }
    static double derivative(DoubleUnaryOperator fn,double x,double tolerance){
        double h=Math.max(1e-2*Math.max(1,Math.abs(x)),64*Math.ulp(x));
        Difference large=central(fn,x,h);
        double last=Double.NaN,best=Double.NaN,bestScore=Double.POSITIVE_INFINITY;
        for(int i=0;i<22;i++){
            h*=.5;
            Difference small=central(fn,x,h);
            double current=(4*small.value-large.value)/3;
            // A near-zero f(x) may result from cancellation of larger AST terms;
            // include the finite-difference arithmetic scale as well as the
            // sample-output ulp estimate.
            double floor=Math.max(8*Math.ulp(Math.max(1,Math.abs(current)))/Math.min(1,h),4*small.roundoff+large.roundoff);
            if(Double.isFinite(last)){
                double error=Math.abs(current-last);
                double score=Math.max(error,floor);
                if(score<bestScore){bestScore=score;best=current;}
                if(error<=Math.max(tolerance,floor))return current;
                if(i>4&&score>bestScore*16&&Double.isFinite(best)&&bestScore<=Math.max(tolerance,32*floor))return best;
            }
            last=current;large=small;
        }
        if(Double.isFinite(best)&&bestScore<=tolerance)return best;
        throw new ArithmeticException("Time Out");
    }
}
