package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Advanced-only, deterministic 2D autonomous systems x'=P(x,y), y'=Q(x,y).
 * Numerical direction fields, bounded RK4 trajectories and local equilibria.
 * Every calculation uses a private variable map and leaves calculator Ans and registers intact.
 */
public final class AdvancedPhasePortrait {
    private AdvancedPhasePortrait(){}
    public static final class Vector {
        public final double x,y,dx,dy;
        Vector(double x,double y,double dx,double dy){this.x=x;this.y=y;this.dx=dx;this.dy=dy;}
    }
    public static final class Point {
        public final double t,x,y;
        Point(double t,double x,double y){this.t=t;this.x=x;this.y=y;}
    }
    public static final class Equilibrium {
        public final double x,y,trace,determinant;
        public final String classification;
        Equilibrium(double x,double y,double trace,double determinant,String classification){
            this.x=x;this.y=y;this.trace=trace;this.determinant=determinant;
            this.classification=classification;
        }
        public String readable(){return String.format(Locale.ROOT,
            "(%.7g, %.7g)  %s  trace=%.6g  det=%.6g",x,y,classification,trace,determinant);}
    }
    public static final class Model {
        public final String first,second;
        public final double xMin,xMax,yMin,yMax;
        private final MathIODocument fx,fy;
        private final Expression.Angle angle;
        private final Map<String,Complex> memory;
        private Model(String p,String q,double x0,double x1,double y0,double y1,
                      Expression.Angle unit,Map<String,Complex> original){
            if(p==null||q==null||p.trim().isEmpty()||q.trim().isEmpty()||
                    p.length()>180||q.length()>180||p.contains("=")||q.contains("="))
                throw new IllegalArgumentException("Enter x' and y' as separate scalar expressions");
            checkWindow(x0,x1);checkWindow(y0,y1);
            if(unit==null)throw new IllegalArgumentException("Angle unit required");
            rejectRandom(p);rejectRandom(q);
            first=p.trim();second=q.trim();fx=MathIODocument.parse(first);fy=MathIODocument.parse(second);
            angle=unit;memory=new HashMap<>(original==null?Collections.emptyMap():original);
            xMin=x0;xMax=x1;yMin=y0;yMax=y1;
            // An invalid formula must not become a blank field without explanation.
            double[] mid=velocity((x0+x1)/2,(y0+y1)/2);
            if(!Double.isFinite(mid[0])||!Double.isFinite(mid[1])){
                // Singularities are permitted (e.g. 1/x) but not an entirely undefined field.
                int valid=0;
                for(int ix=0;ix<3;ix++)for(int iy=0;iy<3;iy++){
                    double[] v=velocity(x0+(x1-x0)*(ix+.5)/3,y0+(y1-y0)*(iy+.5)/3);
                    if(Double.isFinite(v[0])&&Double.isFinite(v[1]))valid++;
                }
                if(valid==0)throw new IllegalArgumentException("Vector field is undefined in the selected window");
            }
        }
        public double[] velocity(double x,double y){
            if(!Double.isFinite(x)||!Double.isFinite(y))return new double[]{Double.NaN,Double.NaN};
            Map<String,Complex> variables=new HashMap<>(memory);
            variables.put("x",Complex.real(x));variables.put("y",Complex.real(y));
            return new double[]{eval(fx,variables),eval(fy,variables)};
        }
        private double eval(MathIODocument expression,Map<String,Complex> variables){
            try{
                Complex v=MathIOEvaluator.eval(expression,angle,variables,Collections.emptyMap());
                if(v==null||!v.finite()||Math.abs(v.im)>1e-9*Math.max(1,Math.abs(v.re))||Math.abs(v.re)>1e12)
                    return Double.NaN;
                return v.re;
            }catch(RuntimeException bad){return Double.NaN;}
        }
        public List<Vector> field(int columns,int rows){
            if(columns<3||columns>41||rows<3||rows>41||columns*rows>900)
                throw new IllegalArgumentException("Field grid must be 3–41 in each direction, at most 900 arrows");
            List<Vector> arrows=new ArrayList<>();
            for(int j=0;j<rows;j++)for(int i=0;i<columns;i++){
                double x=xMin+(xMax-xMin)*(i+.5)/columns,y=yMin+(yMax-yMin)*(j+.5)/rows;
                double[] v=velocity(x,y);if(Double.isFinite(v[0])&&Double.isFinite(v[1]))
                    arrows.add(new Vector(x,y,v[0],v[1]));
            }
            return Collections.unmodifiableList(arrows);
        }
        private double[] rk4(double x,double y,double h){
            double[] k1=velocity(x,y);
            if(!finite(k1))return null;
            double[] k2=velocity(x+h*k1[0]/2,y+h*k1[1]/2);
            if(!finite(k2))return null;
            double[] k3=velocity(x+h*k2[0]/2,y+h*k2[1]/2);
            if(!finite(k3))return null;
            double[] k4=velocity(x+h*k3[0],y+h*k3[1]);
            if(!finite(k4))return null;
            double nx=x+h*(k1[0]+2*k2[0]+2*k3[0]+k4[0])/6;
            double ny=y+h*(k1[1]+2*k2[1]+2*k3[1]+k4[1])/6;
            if(!Double.isFinite(nx)||!Double.isFinite(ny)||Math.abs(nx)>1e12||Math.abs(ny)>1e12)return null;
            return new double[]{nx,ny};
        }
        /** Bounded fixed-step integration in both time directions. Stops at undefined regions
         * and outside the viewport; points are returned in increasing time order. */
        public List<Point> trajectory(double x,double y,double timeSpan,int steps,boolean bothDirections){
            if(!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(timeSpan)||timeSpan<=0||timeSpan>1000||
                    steps<4||steps>3000||!inside(x,y))
                throw new IllegalArgumentException("Seed inside window, positive time ≤1000 and 4–3000 steps required");
            if(!finite(velocity(x,y)))throw new IllegalArgumentException("Trajectory seed is undefined");
            List<Point> back=bothDirections?integrate(x,y,-timeSpan/steps,steps):new ArrayList<>();
            List<Point> forwards=integrate(x,y,timeSpan/steps,steps);
            Collections.reverse(back);
            ArrayList<Point> joined=new ArrayList<>(back.size()+forwards.size()+1);
            joined.addAll(back);joined.add(new Point(0,x,y));joined.addAll(forwards);
            return Collections.unmodifiableList(joined);
        }
        private List<Point> integrate(double x,double y,double dt,int steps){
            ArrayList<Point> path=new ArrayList<>();
            for(int i=1;i<=steps;i++){
                double[] next=rk4(x,y,dt);
                if(next==null||!inside(next[0],next[1]))break;
                // An endpoint alone is not enough to bridge a narrow singularity.
                double[] mid=velocity((x+next[0])/2,(y+next[1])/2);
                if(!finite(mid))break;
                x=next[0];y=next[1];path.add(new Point(i*dt,x,y));
            }
            return path;
        }
        private boolean inside(double x,double y){return x>=xMin&&x<=xMax&&y>=yMin&&y<=yMax;}
        /** Jacobian-based local classification; nonhyperbolic cases are explicitly inconclusive. */
        public Equilibrium equilibrium(double guessX,double guessY){
            AdvancedNumericalSolver.Point candidate=AdvancedNumericalSolver.solve2(
                first,second,guessX,guessY,angle,memory);
            double x=candidate.x,y=candidate.y;
            if(!inside(x,y))throw new IllegalArgumentException("Equilibrium is outside the selected window");
            double hx=1e-5*Math.max(1,Math.abs(x)),hy=1e-5*Math.max(1,Math.abs(y));
            double[] ax=velocity(x+hx,y),bx=velocity(x-hx,y);
            double[] ay=velocity(x,y+hy),by=velocity(x,y-hy);
            if(!finite(ax)||!finite(bx)||!finite(ay)||!finite(by))
                throw new IllegalArgumentException("Cannot estimate Jacobian near equilibrium");
            double a=(ax[0]-bx[0])/(2*hx),b=(ay[0]-by[0])/(2*hy);
            double c=(ax[1]-bx[1])/(2*hx),d=(ay[1]-by[1])/(2*hy);
            double trace=a+d,det=a*d-b*c,disc=trace*trace-4*det;
            double eps=1e-7*Math.max(1,Math.abs(a)+Math.abs(b)+Math.abs(c)+Math.abs(d));
            String classification;
            if(det< -eps)classification="Saddle (unstable)";
            else if(Math.abs(det)<=eps||Math.abs(trace)<=eps)
                classification="Nonhyperbolic / linearization inconclusive";
            else if(disc<-eps)classification=trace<0?"Stable spiral":"Unstable spiral";
            else classification=trace<0?"Stable node":"Unstable node";
            return new Equilibrium(x,y,trace,det,classification);
        }
        /** Downsample a trajectory to the Advanced Notebook's 63-row XY import limit.
         * Always preserves both ends and does not mutate the original trajectory. */
        public String trajectoryXYcsv(List<Point> path,int maxRows){
            if(path==null||path.size()<2||path.size()>6001||maxRows<2||maxRows>63)
                throw new IllegalArgumentException("Need a trajectory and 2–63 worksheet rows");
            int rows=Math.min(maxRows,path.size());
            StringBuilder out=new StringBuilder("x,y\n");
            for(int i=0;i<rows;i++){
                int index=(int)((long)i*(path.size()-1)/(rows-1));
                Point p=path.get(index);
                out.append(p.x).append(',').append(p.y).append('\n');
            }
            return out.toString();
        }
        public String trajectoryCsv(List<Point> path){
            StringBuilder out=new StringBuilder("t,x,y\n");
            if(path==null||path.size()>6001)throw new IllegalArgumentException("Invalid trajectory");
            for(Point p:path)out.append(p.t).append(',').append(p.x).append(',').append(p.y).append('\n');
            return out.toString();
        }
    }
    private static void checkWindow(double a,double b){
        if(!Double.isFinite(a)||!Double.isFinite(b)||b<=a||b-a<1e-6||b-a>1e7)
            throw new IllegalArgumentException("Finite increasing window with span 1e-6…1e7 required");
    }
    private static void rejectRandom(String text){
        String s=text.toLowerCase(Locale.ROOT);
        if(s.contains("random")||s.contains("ran#")||s.contains("ranint"))
            throw new IllegalArgumentException("Vector fields must be deterministic");
    }
    private static boolean finite(double[] v){return v!=null&&Double.isFinite(v[0])&&Double.isFinite(v[1]);}
    public static Model create(String p,String q,double x0,double x1,double y0,double y1,
                               Expression.Angle angle,Map<String,Complex> variables){
        return new Model(p,q,x0,x1,y0,y1,angle,variables);
    }
}
