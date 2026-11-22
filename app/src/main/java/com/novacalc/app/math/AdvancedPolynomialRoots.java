package com.novacalc.app.math;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Isolates all finite real polynomial roots up to the existing CAS degree cap.
 * Uses derivative critical points to recover even-multiplicity/tangent roots.
 * Numeric approximations only, not a complete algebraic or complex CAS. */
public final class AdvancedPolynomialRoots {
    private AdvancedPolynomialRoots() {}
    private static double eval(double[] c,double x){double y=0;
        for(int i=c.length-1;i>=0;i--) y=Math.fma(y,x,c[i]);return y;}
    private static double scale(double[] c,double x){double y=0,t=Math.abs(x);
        for(int i=c.length-1;i>=0;i--)y=y*t+Math.abs(c[i]);return y;}
    private static void add(List<Double> roots,double x){
        if(!Double.isFinite(x))return;
        for(double previous:roots)if(Math.abs(previous-x)<=1e-7*Math.max(1,Math.max(Math.abs(previous),Math.abs(x))))return;
        roots.add(x);
    }
    private static double bisect(double[] c,double low,double high){
        double a=low,b=high,fa=eval(c,a);
        for(int k=0;k<110;k++){
            double m=a+(b-a)*.5;if(m==a||m==b)break;
            double fm=eval(c,m);
            if(!Double.isFinite(fm))throw new IllegalArgumentException("Root interval overflow");
            if(fm==0)return m;
            if(Math.signum(fm)==Math.signum(fa)){a=m;fa=fm;}else b=m;
        }
        return a+(b-a)*.5;
    }
    private static List<Double> isolate(double[] c,double bound){
        int degree=c.length-1;List<Double> roots=new ArrayList<>();
        if(degree==0)return roots;
        if(degree==1){add(roots,-c[0]/c[1]);return roots;}
        double[] derivative=new double[degree];for(int i=1;i<=degree;i++)derivative[i-1]=c[i]*i;
        List<Double> critical=isolate(derivative,bound);
        List<Double> knots=new ArrayList<>();knots.add(-bound);
        for(double x:critical)if(x>-bound&&x<bound)knots.add(x);
        knots.add(bound);Collections.sort(knots);
        for(int k=1;k<knots.size();k++){
            double a=knots.get(k-1),b=knots.get(k);
            double fa=eval(c,a),fb=eval(c,b);
            if(!Double.isFinite(fa)||!Double.isFinite(fb))throw new IllegalArgumentException("Root evaluation overflow; rescale the expression");
            if(fa==0)add(roots,a);if(fb==0)add(roots,b);
            if(fa*fb<0 || (Math.signum(fa)!=Math.signum(fb)&&fa!=0&&fb!=0))add(roots,bisect(c,a,b));
        }
        Collections.sort(roots);return roots;
    }
    public static List<Double> realRoots(AdvancedPolynomialCas.Poly p){
        if(p==null)throw new IllegalArgumentException("Polynomial required");
        if(p.degree()==0){if(p.zero())throw new IllegalArgumentException("Zero polynomial: all real numbers are solutions");return Collections.emptyList();}
        // Exact square-free reduction eliminates repeated factors before the
        // numerical search; this prevents false clusters near flat roots.
        AdvancedPolynomialCas.Poly squarefree=p.divide(p.gcd(p.derivative())).quotient;
        p=squarefree;
        double lead=Math.abs(p.coefficient(p.degree()).value());
        if(!Double.isFinite(lead)||lead==0)throw new IllegalArgumentException("Unsupported leading coefficient");
        double bound=1;
        for(int i=0;i<p.degree();i++){
            double ratio=Math.abs(p.coefficient(i).value())/lead;
            if(!Double.isFinite(ratio))throw new IllegalArgumentException("Coefficient ratio overflows");
            bound=Math.max(bound,1+ratio);
        }
        if(bound>1000000)throw new IllegalArgumentException("Root bound exceeds 1,000,000; rescale polynomial");
        double[] c=new double[p.degree()+1];
        double max=0;for(int i=0;i<c.length;i++)max=Math.max(max,Math.abs(p.coefficient(i).value()));
        for(int i=0;i<c.length;i++)c[i]=p.coefficient(i).value()/max;
        return Collections.unmodifiableList(isolate(c,bound));
    }
    public static String report(String polynomial){
        AdvancedPolynomialCas.Poly p=AdvancedPolynomialCas.parse(polynomial);List<Double> roots=realRoots(p);
        StringBuilder b=new StringBuilder("Numerical real polynomial roots (degree ").append(p.degree()).append(")\n");
        if(roots.isEmpty())return b.append("No detected real roots").toString();
        for(int i=0;i<roots.size();i++){
            double x=roots.get(i);b.append(String.format(Locale.ROOT,"x%d ≈ %.12g (residual %.3g)%n",i+1,x,p.evaluate(x)));
        }
        return b.toString();
    }
}
