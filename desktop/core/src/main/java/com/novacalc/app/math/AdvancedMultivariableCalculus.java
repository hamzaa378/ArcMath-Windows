package com.novacalc.app.math;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Advanced-only, scoped two-variable differential calculus; never modifies the caller's registers.
 * Numerical results are estimates, not exact symbolic derivatives or global optimization guarantees.
 */
public final class AdvancedMultivariableCalculus {
    private AdvancedMultivariableCalculus() {}
    public static final class Derivatives {
        public final String function;
        public final double x,y,value,fx,fy,fxx,fxy,fyy,determinant;
        public final String classification;
        private Derivatives(String f,double x,double y,double v,double dx,double dy,
                            double dxx,double dxy,double dyy,String cls){
            function=f;this.x=x;this.y=y;value=v;fx=dx;fy=dy;
            fxx=dxx;fxy=dxy;fyy=dyy;determinant=dxx*dyy-dxy*dxy;classification=cls;
        }
        public String readable(){return String.format(Locale.ROOT,
            "ADVANCED • MULTIVARIABLE CALCULUS\nf(x,y) = %s\nAt (x,y) = (%.9g, %.9g)\n"+
            "f = %.10g\nGradient: (%.10g, %.10g)\n"+
            "Hessian: [[%.10g, %.10g], [%.10g, %.10g]]\n"+
            "Hessian determinant = %.10g\nStationary-point classification: %s\n"+
            "Centered finite differences; results are local numerical estimates. " +
            "A non-stationary point is not classified as an extremum.",
            function,x,y,value,fx,fy,fxx,fxy,fxy,fyy,determinant,classification);
        }
        public String csv(){return "x,y,f,df_dx,df_dy,d2f_dx2,d2f_dxdy,d2f_dy2,hessian_determinant\n"+
            x+","+y+","+value+","+fx+","+fy+","+fxx+","+fxy+","+fyy+","+determinant+"\n";}
    }
    public static final class Minimum {
        public final Derivatives solution;
        public final int iterations;
        private Minimum(Derivatives d,int i){solution=d;iterations=i;}
        public String readable(){return "DAMPED NEWTON • LOCAL MINIMUM\n"+solution.readable()+
            "\nIterations: "+iterations+"\nConverged from the supplied starting point, " +
            "not a guarantee of the global minimum. Hessian must be positive definite at every step.";}
    }
    private static final class Fn {
        final String formula;
        final MathIODocument ast;
        final Expression.Angle angle;
        final Map<String,Complex> local;
        Fn(String input,Expression.Angle unit,Map<String,Complex> variables){
            if(input==null||input.trim().isEmpty()||input.length()>160||input.contains("=")||
               input.toLowerCase(Locale.ROOT).contains("ran#")||
               input.toLowerCase(Locale.ROOT).contains("random")||
               input.toLowerCase(Locale.ROOT).contains("ranint"))
                throw new IllegalArgumentException("Use a deterministic f(x,y) expression of at most 160 characters");
            formula=input.trim();angle=unit==null?Expression.Angle.RAD:unit;
            ast=MathIODocument.parse(formula);
            local=new HashMap<>(variables==null?Collections.emptyMap():variables);
        }
        double eval(double x,double y){
            if(!Double.isFinite(x)||!Double.isFinite(y)||Math.abs(x)>1e7||Math.abs(y)>1e7)
                throw new IllegalArgumentException("Coordinates must be finite and within ±10 million");
            local.put("x",Complex.real(x));local.put("y",Complex.real(y));
            try{
                Complex result=MathIOEvaluator.eval(ast,angle,local,Collections.emptyMap());
                if(result==null||!result.finite()||Math.abs(result.im)>1e-9*Math.max(1,Math.abs(result.re))||
                   !Double.isFinite(result.re)||Math.abs(result.re)>1e14)
                    throw new IllegalArgumentException("Function is not finite and real near this point");
                return result.re;
            }catch(RuntimeException ex){throw new IllegalArgumentException("f(x,y) undefined at or near the requested coordinates",ex);}
        }
    }
    private static double step(double x){return Math.max(1e-4,1e-3*Math.max(1,Math.abs(x)));}
    private static Derivatives calculate(Fn fn,double x,double y){
        double hx=step(x),hy=step(y),f=fn.eval(x,y);
        double xp=fn.eval(x+hx,y),xm=fn.eval(x-hx,y);
        double yp=fn.eval(x,y+hy),ym=fn.eval(x,y-hy);
        double dx=(xp-xm)/(2*hx),dy=(yp-ym)/(2*hy);
        // Richardson-extrapolated first derivatives: O(h^4) for smooth functions.
        double sx=(fn.eval(x+hx/2,y)-fn.eval(x-hx/2,y))/hx;
        double sy=(fn.eval(x,y+hy/2)-fn.eval(x,y-hy/2))/hy;
        double gx=(4*sx-dx)/3,gy=(4*sy-dy)/3;
        // A symmetric central slope can disguise a cusp (abs(x) at zero).
        // For smooth functions the difference between one-sided slopes halves
        // as h halves; a kink retains approximately the same jump.
        double jumpX=Math.abs((xp-f)/hx-(f-xm)/hx);
        double jumpY=Math.abs((yp-f)/hy-(f-ym)/hy);
        double jumpXHalf=Math.abs((fn.eval(x+hx/2,y)-f)/(hx/2)-
                (f-fn.eval(x-hx/2,y))/(hx/2));
        double jumpYHalf=Math.abs((fn.eval(x,y+hy/2)-f)/(hy/2)-
                (f-fn.eval(x,y-hy/2))/(hy/2));
        if((jumpX>1e-5&&jumpXHalf>0.78*jumpX)||
           (jumpY>1e-5&&jumpYHalf>0.78*jumpY))
            throw new IllegalArgumentException("Non-smooth cusp or kink at the requested point");
        if(Math.abs(dx-sx)>Math.max(5e-5,1e-3*Math.max(Math.abs(dx),Math.abs(sx)))||
           Math.abs(dy-sy)>Math.max(5e-5,1e-3*Math.max(Math.abs(dy),Math.abs(sy))))
            throw new IllegalArgumentException("The function may be non-smooth at this point; derivative not reliable");
        double xx=(xp-2*f+xm)/(hx*hx),yy=(yp-2*f+ym)/(hy*hy);
        double xy=(fn.eval(x+hx,y+hy)-fn.eval(x+hx,y-hy)-
                   fn.eval(x-hx,y+hy)+fn.eval(x-hx,y-hy))/(4*hx*hy);
        double det=xx*yy-xy*xy;
        if(!Double.isFinite(gx)||!Double.isFinite(gy)||!Double.isFinite(det))
            throw new IllegalArgumentException("Derivative overflow");
        double gradient=Math.hypot(gx,gy),tolerance=2e-5*Math.max(1,Math.abs(f));
        double curvatureTol=1e-6*Math.max(1,Math.max(Math.abs(xx),Math.abs(yy)));
        String cls;
        if(gradient>tolerance)cls="Not stationary";
        else if(det>curvatureTol&&xx>curvatureTol)cls="Local minimum (second-derivative test)";
        else if(det>curvatureTol&&xx < -curvatureTol)cls="Local maximum (second-derivative test)";
        else if(det < -curvatureTol)cls="Saddle (second-derivative test)";
        else cls="Inconclusive/flat (second-derivative test)";
        return new Derivatives(fn.formula,x,y,f,gx,gy,xx,xy,yy,cls);
    }
    public static Derivatives derivatives(String f,Expression.Angle unit,Map<String,Complex> vars,double x,double y){
        return calculate(new Fn(f,unit,vars),x,y);
    }
    /** Damped Newton for a strict local minimum, with step clipping, descent and a backtracking line search. */
    public static Minimum localMinimum(String f,Expression.Angle unit,Map<String,Complex> vars,double x,double y){
        Fn fn=new Fn(f,unit,vars);
        Derivatives d=null;
        for(int iter=0;iter<=32;iter++){
            d=calculate(fn,x,y);
            if(Math.hypot(d.fx,d.fy)<2e-6&&d.classification.startsWith("Local minimum"))
                return new Minimum(d,iter);
            double det=d.determinant;
            if(!(d.fxx>1e-8&&det>1e-10))
                throw new IllegalArgumentException("Newton minimization requires a positive-definite Hessian");
            double vx=(d.fyy*d.fx-d.fxy*d.fy)/det;
            double vy=(-d.fxy*d.fx+d.fxx*d.fy)/det;
            double norm=Math.hypot(vx,vy);
            if(!(norm>0)||!Double.isFinite(norm))throw new IllegalArgumentException("Newton step invalid");
            if(norm>20){vx*=20/norm;vy*=20/norm;}
            double alpha=1;boolean accepted=false;
            for(int t=0;t<32;t++,alpha*=.5){
                try{
                    double nv=fn.eval(x-alpha*vx,y-alpha*vy);
                    if(nv<=d.value-1e-4*alpha*(d.fx*vx+d.fy*vy)){
                        x-=alpha*vx;y-=alpha*vy;accepted=true;break;
                    }
                }catch(IllegalArgumentException ignored){/* Invalid trial is never committed. */}
            }
            if(!accepted)throw new IllegalArgumentException("Line search stalled; no reliable local minimum found");
        }
        throw new IllegalArgumentException("Newton minimization did not converge in 32 iterations");
    }
}
