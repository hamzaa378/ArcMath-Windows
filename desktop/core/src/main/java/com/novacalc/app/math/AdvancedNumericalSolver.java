package com.novacalc.app.math;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Advanced-only numeric 2-variable root finder and bounded RK4 ODE integrator.
 * All expressions are evaluated with the existing AST, in scoped variables.
 * No changes to the calculator's Ans, memory, or hardware-emulation state. */
public final class AdvancedNumericalSolver {
    private AdvancedNumericalSolver(){}
    private static String checked(String expression){
        if(expression==null||expression.trim().isEmpty()||expression.length()>160||expression.contains("="))
            throw new IllegalArgumentException("Enter a scalar expression without '='");
        String clean=expression.trim();MathIODocument.parse(clean);return clean;
    }
    private static double eval(MathIODocument compiled,Expression.Angle angle,Map<String,Complex> bindings,
                               double x,double y){
        HashMap<String,Complex> args=new HashMap<>(bindings==null?Collections.emptyMap():bindings);
        args.put("x",Complex.real(x));args.put("y",Complex.real(y));
        Complex result=MathIOEvaluator.eval(compiled,angle,args,Collections.emptyMap());
        if(result==null||!result.finite()||Math.abs(result.im)>1e-9*Math.max(1,Math.abs(result.re))||
                !Double.isFinite(result.re)||Math.abs(result.re)>1e12)
            throw new IllegalArgumentException("Function undefined or outside numeric range");
        return result.re;
    }
    public static final class Point {
        public final double x,y;
        public final int iterations;
        Point(double x,double y,int iterations){this.x=x;this.y=y;this.iterations=iterations;}
        public String readable(){return String.format(Locale.ROOT,"x = %.12g\ny = %.12g\nIterations = %d",x,y,iterations);}
    }
    /** Damped Newton solve of f(x,y)=g(x,y)=0 starting from a supplied seed.
     * Reports failure for singular Jacobians / non-convergence rather than fake roots. */
    public static Point solve2(String first,String second,double x,double y,
                               Expression.Angle angle,Map<String,Complex> vars){
        final MathIODocument f=MathIODocument.parse(checked(first)),
                             g=MathIODocument.parse(checked(second));
        if(angle==null||!Double.isFinite(x)||!Double.isFinite(y)||Math.abs(x)>1e8||Math.abs(y)>1e8)
            throw new IllegalArgumentException("Finite initial x,y and angle unit required");
        for(int iter=0;iter<48;iter++){
            double a=eval(f,angle,vars,x,y),b=eval(g,angle,vars,x,y);
            if(Math.hypot(a,b)<1e-9)return new Point(x,y,iter);
            double hx=1e-5*Math.max(1,Math.abs(x)),hy=1e-5*Math.max(1,Math.abs(y));
            double ax=(eval(f,angle,vars,x+hx,y)-eval(f,angle,vars,x-hx,y))/(2*hx);
            double ay=(eval(f,angle,vars,x,y+hy)-eval(f,angle,vars,x,y-hy))/(2*hy);
            double bx=(eval(g,angle,vars,x+hx,y)-eval(g,angle,vars,x-hx,y))/(2*hx);
            double by=(eval(g,angle,vars,x,y+hy)-eval(g,angle,vars,x,y-hy))/(2*hy);
            double det=ax*by-ay*bx;
            if(!Double.isFinite(det)||Math.abs(det)<1e-12*Math.max(1,Math.hypot(ax,bx)*Math.hypot(ay,by)))
                throw new IllegalArgumentException("Singular / poorly conditioned Jacobian near supplied point");
            double dx=(-a*by+ay*b)/det,dy=(-ax*b+bx*a)/det;
            boolean accepted=false;
            for(int k=0;k<20;k++){
                double scale=Math.scalb(1.0,-k),nx=x+scale*dx,ny=y+scale*dy;
                if(!Double.isFinite(nx)||!Double.isFinite(ny)||Math.abs(nx)>1e8||Math.abs(ny)>1e8)continue;
                try{
                    double r=Math.hypot(eval(f,angle,vars,nx,ny),eval(g,angle,vars,nx,ny));
                    if(r<Math.hypot(a,b)){x=nx;y=ny;accepted=true;break;}
                }catch(RuntimeException ignored){/* backtrack around undefined points */}
            }
            if(!accepted)throw new IllegalArgumentException("Newton iteration stalled; try a different initial guess");
        }
        throw new IllegalArgumentException("No converged solution within 48 iterations");
    }
    public static final class OdeTable {
        private final String csv,readable;
        OdeTable(String csv,String readable){this.csv=csv;this.readable=readable;}
        public String csv(){return csv;}
        public String readable(){return readable;}
    }
    /** RK4 initial-value ODE y'=F(x,y), with finite step count and endpoint.
     * Controlled by caller; not a proof of stability or error bound. */
    public static OdeTable solveOde(String expression,double x0,double y0,double end,int steps,
                                    Expression.Angle angle,Map<String,Complex> vars){
        MathIODocument formula=MathIODocument.parse(checked(expression));
        if(angle==null||steps<2||steps>3000||!Double.isFinite(x0)||!Double.isFinite(y0)||
                !Double.isFinite(end)||!Double.isFinite(end-x0)||end==x0||Math.abs(end-x0)>1e6)
            throw new IllegalArgumentException("Use 2–3000 steps and a finite nonzero integration interval");
        StringBuilder csv=new StringBuilder("x,y,dy_dx\n");
        StringBuilder report=new StringBuilder("RK4 INITIAL VALUE TABLE\n");
        double x=x0,y=y0,h=(end-x0)/steps;
        for(int i=0;i<=steps;i++){
            double slope=eval(formula,angle,vars,x,y);
            csv.append(x).append(',').append(y).append(',').append(slope).append('\n');
            if(i<12)report.append(String.format(Locale.ROOT,"x=%.8g  y=%.9g\n",x,y));
            if(i==steps)break;
            double k1=slope,k2=eval(formula,angle,vars,x+h/2,y+h*k1/2),
                   k3=eval(formula,angle,vars,x+h/2,y+h*k2/2),
                   k4=eval(formula,angle,vars,x+h,y+h*k3);
            double next=y+h*(k1+2*k2+2*k3+k4)/6;
            if(!Double.isFinite(next)||Math.abs(next)>1e12)
                throw new IllegalArgumentException("ODE solution diverged; narrow interval or reduce step size");
            y=next;x=i==steps-1?end:x0+(i+1)*h;
        }
        if(steps>=12)report.append("… remaining steps in CSV\n");
        report.append(String.format(Locale.ROOT,"Final y(%.10g) = %.12g\n",x,y));
        return new OdeTable(csv.toString(),report.toString());
    }
}
