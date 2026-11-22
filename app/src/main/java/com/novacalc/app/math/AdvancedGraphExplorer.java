package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Read-only Advanced graph investigations and linked numerical tables.
 * Evaluates through EnhancedGraphWorkspace's existing AST, never through the
 * emulated physical calculators. Numerical candidates are checked for finite
 * residuals; poles are not reported as roots.
 */
public final class AdvancedGraphExplorer {
    private AdvancedGraphExplorer() {}
    public static final int MAX_SCAN_STEPS=2400, MAX_ROWS=121, MAX_EVENTS=128;
    private static final double GOLD=(Math.sqrt(5)-1)/2;
    public enum Kind { ROOT, INTERSECTION, MINIMUM, MAXIMUM, INFLECTION }

    public static final class Event {
        public final Kind kind;
        public final double x,y;
        public final String label;
        Event(Kind kind,double x,double y,String label){this.kind=kind;this.x=x;this.y=y;this.label=label;}
    }
    public static final class Report {
        public final double from,to;
        private final List<Event> events;
        Report(double a,double b,List<Event> values){from=a;to=b;events=Collections.unmodifiableList(values);}
        public List<Event> events(){return events;}
        public String readable(){
            StringBuilder out=new StringBuilder(String.format(Locale.ROOT,"GRAPH EXPLORER  [%.8g, %.8g]\n",from,to));
            if(events.isEmpty())return out.append("No verified events found at this resolution.\n").toString();
            for(Event e:events)out.append(e.kind).append("  ").append(e.label)
                    .append(String.format(Locale.ROOT,"  x=%.10g  y=%.10g\n",e.x,e.y));
            return out.toString();
        }
        public String csv(){
            StringBuilder out=new StringBuilder("kind,curve,x,y\n");
            for(Event e:events)out.append(e.kind).append(',').append(e.label).append(',')
                    .append(e.x).append(',').append(e.y).append('\n');
            return out.toString();
        }
    }
    private interface Scalar { double at(double x); }
    private static double safe(Scalar function,double x){
        try{double y=function.at(x);return Double.isFinite(y)&&Math.abs(y)<1e12?y:Double.NaN;}
        catch(RuntimeException ignored){return Double.NaN;}
    }
    private static void interval(double a,double b){
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(b-a)||
                !(b>a)||b-a<1e-9||b-a>1e9)
            throw new IllegalArgumentException("Use a finite increasing interval (width 10^-9 to 10^9)");
    }
    private static double tolerance(double scale){return 2e-9*Math.max(1,scale);}
    private static double bisect(Scalar f,double lo,double hi,double a,double b){
        if(a==0)return lo;if(b==0)return hi;
        for(int i=0;i<85;i++){
            double mid=lo+(hi-lo)/2.0;
            if(mid==lo||mid==hi)break;
            double value=safe(f,mid);
            if(!Double.isFinite(value))return Double.NaN;
            if(value==0)return mid;
            if(Math.signum(value)==Math.signum(a)){lo=mid;a=value;}
            else{hi=mid;b=value;}
        }
        return lo+(hi-lo)/2;
    }
    private static double minimizeAbsolute(Scalar f,double lo,double hi){
        double p=hi-GOLD*(hi-lo),q=lo+GOLD*(hi-lo);
        double fp=Math.abs(safe(f,p)),fq=Math.abs(safe(f,q));
        for(int j=0;j<95;j++){
            if(fp<fq){hi=q;q=p;fq=fp;p=hi-GOLD*(hi-lo);fp=Math.abs(safe(f,p));}
            else{lo=p;p=q;fp=fq;q=lo+GOLD*(hi-lo);fq=Math.abs(safe(f,q));}
        }
        return lo+(hi-lo)/2;
    }
    private static void put(ArrayList<Event> events,Kind kind,double x,double y,String name,double step){
        if(!Double.isFinite(x)||!Double.isFinite(y))return;
        for(Event previous:events){
            if(previous.kind==kind&&previous.label.equals(name)&&Math.abs(previous.x-x)<Math.abs(step)*.18)return;
        }
        if(events.size()>=MAX_EVENTS)throw new IllegalArgumentException("Too many graph events; narrow the X interval");
        events.add(new Event(kind,x,y,name));
    }
    private static double derivative(Scalar f,double x,double h){
        double a=safe(f,x-h),b=safe(f,x+h);
        if(!Double.isFinite(a)||!Double.isFinite(b))return Double.NaN;
        return (b-a)/(2*h);
    }
    private static double second(Scalar f,double x,double h){
        double a=safe(f,x-h),b=safe(f,x),c=safe(f,x+h);
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(c))return Double.NaN;
        return ((a-b)/h+(c-b)/h)/h;
    }
    /** Search for all numerically verified roots and smooth extrema/inflections.
     * F(x) may be the difference between two selected plotted functions.
     * A bounded grid can miss tightly clustered events: this is an explorer,
     * not a mathematical proof of completeness. */
    public static Report investigate(EnhancedGraphWorkspace graph,int first,int second,
                                     double from,double to,int steps){
        if(graph==null)throw new IllegalArgumentException("Graph required");
        if(first<0||first>=graph.formulas().size()||second<-1||second>=graph.formulas().size()||second==first)
            throw new IllegalArgumentException("Choose one function, or two different functions");
        interval(from,to);
        if(steps<80||steps>MAX_SCAN_STEPS)throw new IllegalArgumentException("Use 80 to 2400 scan steps");
        final Scalar f=x->{double a=graph.value(first,x);
            return second<0?a:a-graph.value(second,x);};
        final double step=(to-from)/steps;
        final String label=second<0?"f"+(first+1):"f"+(first+1)+"-f"+(second+1);
        final Kind rootKind=second<0?Kind.ROOT:Kind.INTERSECTION;
        double[] values=new double[steps+1];
        for(int i=0;i<=steps;i++)values[i]=safe(f,i==steps?to:from+step*i);
        ArrayList<Event> found=new ArrayList<>();
        for(int i=0;i<steps;i++){
            double a=values[i],b=values[i+1];
            if(!Double.isFinite(a)||!Double.isFinite(b))continue;
            double left=from+step*i,right=i==steps-1?to:left+step;
            double x=Double.NaN;
            if(a==0)x=left;
            else if(b==0)x=right;
            else if(a*b<0)x=bisect(f,left,right,a,b);
            if(Double.isFinite(x)){
                double residual=safe(f,x),y=safe(v->graph.value(first,v),x);
                double scale=Math.max(Math.abs(a),Math.abs(b));
                if(Double.isFinite(residual)&&Math.abs(residual)<=tolerance(scale))
                    put(found,rootKind,x,y,label,step);
            }
        }
        for(int i=1;i<steps;i++){
            double a=values[i-1],b=values[i],c=values[i+1];
            if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(c))continue;
            double mid=from+i*step,near=from+(i-1)*step,far=from+(i+1)*step;
            if(Math.abs(b)<=Math.abs(a)&&Math.abs(b)<=Math.abs(c)){
                double x=minimizeAbsolute(f,near,far),r=safe(f,x);
                double scale=Math.max(Math.abs(a),Math.abs(c));
                if(Double.isFinite(r)&&Math.abs(r)<=tolerance(scale)){
                    double y=safe(v->graph.value(first,v),x);
                    put(found,rootKind,x,y,label,step);
                }
            }
            // Use actual local values rather than numerical derivatives to
            // classify extrema; the refined point is checked on both sides.
            boolean min=b<a&&b<c,max=b>a&&b>c;
            if(min||max){
                Scalar sign=min?f:x->-f.at(x);
                double x=goldenMinimum(sign,near,far);
                double check=Math.max(Math.abs(step)*.15,1e-7*Math.max(1,Math.abs(x)));
                double center=safe(f,x),l=safe(f,x-check),r=safe(f,x+check);
                if(Double.isFinite(center)&&Double.isFinite(l)&&Double.isFinite(r)&&
                        (min?center<l&&center<r:center>l&&center>r)){
                    double y=safe(v->graph.value(first,v),x);
                    put(found,min?Kind.MINIMUM:Kind.MAXIMUM,x,y,label,step);
                }
            }
            // Discrete curvature sign-change, refined using second derivative.
            if(i>=2&&i+2<=steps){
                double s1=second(f,mid-step,step*.4),s2=second(f,mid+step,step*.4);
                if(Double.isFinite(s1)&&Double.isFinite(s2)&&s1*s2<0){
                    Scalar curvature=x->second(f,x,step*.3);
                    double x=bisect(curvature,mid-step,mid+step,s1,s2);
                    double y=safe(v->graph.value(first,v),x),verified=second(f,x,step*.3);
                    if(Double.isFinite(verified)&&Math.abs(verified)<=
                            .03*Math.max(1,Math.max(Math.abs(s1),Math.abs(s2))))
                        put(found,Kind.INFLECTION,x,y,label,step);
                }
            }
        }
        found.sort((a,b)->{int c=Double.compare(a.x,b.x);return c!=0?c:a.kind.compareTo(b.kind);});
        return new Report(from,to,found);
    }
    private static double goldenMinimum(Scalar f,double left,double right){
        double p=right-GOLD*(right-left),q=left+GOLD*(right-left);
        double fp=safe(f,p),fq=safe(f,q);
        for(int j=0;j<72;j++){
            if(fp<fq){right=q;q=p;fq=fp;p=right-GOLD*(right-left);fp=safe(f,p);}
            else{left=p;p=q;fp=fq;q=left+GOLD*(right-left);fq=safe(f,q);}
        }
        return (left+right)/2;
    }
    public static final class FunctionTable {
        private final String csv,report;
        FunctionTable(String csv,String report){this.csv=csv;this.report=report;}
        public String csv(){return csv;}
        public String readable(){return report;}
    }
    /** Refined local Simpson integration. Discontinuities are reported as a
     * missing cumulative-area cell rather than a plausible but wrong value. */
    private static double stableSegment(EnhancedGraphWorkspace graph,int function,double from,double to){
        if(!(to>from))return Double.NaN;
        double previous=Double.NaN;
        for(int resolution:new int[]{16,64}){
            double h=(to-from)/resolution,weighted=0;
            for(int k=0;k<=resolution;k++){
                double x=k==resolution?to:from+k*h;
                double y=safe(v->graph.value(function,v),x);
                if(!Double.isFinite(y))return Double.NaN;
                weighted+=(k==0||k==resolution?1:k%2==0?2:4)*y;
            }
            double current=weighted*h/3;
            if(!Double.isFinite(current))return Double.NaN;
            if(Double.isFinite(previous)&&Math.abs(previous-current)>1e-4*Math.max(1,Math.abs(current)))
                return Double.NaN;
            previous=current;
        }
        return previous;
    }
    /** All visible y=f(x) functions, their slopes, and cumulative signed area.
     * Nonfinite samples become blank CSV fields instead of poisoning a row. */
    public static FunctionTable functionTable(EnhancedGraphWorkspace g,double a,double b,int rows){
        if(g==null||g.formulas().isEmpty())throw new IllegalArgumentException("Add y=f(x) plots first");
        interval(a,b);if(rows<2||rows>MAX_ROWS)throw new IllegalArgumentException("Use 2 to 121 rows");
        StringBuilder csv=new StringBuilder("x");StringBuilder report=new StringBuilder("LINKED GRAPH TABLE\n");
        int n=g.formulas().size();
        for(int j=0;j<n;j++)csv.append(",f").append(j+1).append(",df").append(j+1).append(",area").append(j+1);
        csv.append('\n');
        double[] prior=new double[n],accum=new double[n];boolean[] valid=new boolean[n];
        double dx=(b-a)/(rows-1);
        for(int i=0;i<rows;i++){
            double x=i==rows-1?b:a+dx*i;
            csv.append(x);if(i<12)report.append(String.format(Locale.ROOT,"x=%.8g",x));
            for(int j=0;j<n;j++){
                final int index=j;double y=safe(v->g.value(index,v),x);
                double slope=Double.NaN;
                if(Double.isFinite(y)){
                    try{slope=g.derivative(j,x);}catch(RuntimeException ignored){}
                }
                if(i==0){accum[j]=0;valid[j]=Double.isFinite(y);}
                else if(valid[j]&&Double.isFinite(y)){
                    double segment=stableSegment(g,index,x-dx,x);
                    if(!Double.isFinite(segment)){valid[j]=false;accum[j]=Double.NaN;}
                    else accum[j]+=segment;
                }else{valid[j]=false;accum[j]=Double.NaN;}
                csv.append(',');if(Double.isFinite(y))csv.append(y);
                csv.append(',');if(Double.isFinite(slope))csv.append(slope);
                csv.append(',');if(Double.isFinite(accum[j]))csv.append(accum[j]);
                if(i<12)report.append(String.format(Locale.ROOT,"   f%d=%s",j+1,
                        Double.isFinite(y)?String.format(Locale.ROOT,"%.7g",y):"undefined"));
                prior[j]=y;
            }
            csv.append('\n');if(i<12)report.append('\n');
        }
        if(rows>12)report.append("… remaining ").append(rows-12).append(" rows in CSV\n");
        return new FunctionTable(csv.toString(),report.toString());
    }
    /** Parameter t, physical x/y coordinates, derivatives, and chord-length.
     * Works for both polar and parametric curves without modifying trace. */
    public static FunctionTable curvedTable(EnhancedGraphWorkspace g,int curve,int rows){
        if(g==null)throw new IllegalArgumentException("Graph required");
        if(rows<2||rows>MAX_ROWS)throw new IllegalArgumentException("Use 2 to 121 rows");
        double[] range=g.extraParameterDomain(curve);interval(range[0],range[1]);
        StringBuilder csv=new StringBuilder("t,x,y,dx_dt,dy_dt,slope,chord_length\n");
        StringBuilder summary=new StringBuilder("POLAR / PARAMETRIC TABLE\n");
        double[] last=null;double distance=0;
        for(int i=0;i<rows;i++){
            double t=i==rows-1?range[1]:range[0]+(range[1]-range[0])*i/(rows-1.0);
            double[] p=g.extraCoordinates(curve,t);
            if(last!=null&&Double.isFinite(p[0])&&Double.isFinite(p[1])&&
                    Double.isFinite(last[0])&&Double.isFinite(last[1]))distance+=Math.hypot(p[0]-last[0],p[1]-last[1]);
            else if(last!=null)distance=Double.NaN;
            double dx=Double.NaN,dy=Double.NaN,slope=Double.NaN;
            try{EnhancedGraphWorkspace.CurveGeometry geom=g.extraGeometry(curve,t);
                dx=geom.dx;dy=geom.dy;slope=geom.slope;
            }catch(RuntimeException ignored){}
            csv.append(t).append(',');append(csv,p[0]);csv.append(',');append(csv,p[1]);csv.append(',');
            append(csv,dx);csv.append(',');append(csv,dy);csv.append(',');append(csv,slope);
            csv.append(',');append(csv,distance);csv.append('\n');
            if(i<12)summary.append(String.format(Locale.ROOT,"t=%.7g  x=%.7g  y=%.7g\n",t,p[0],p[1]));
            last=p;
        }
        if(rows>12)summary.append("… remaining ").append(rows-12).append(" rows in CSV\n");
        summary.append("Chord length is a sampled estimate, not the refined arc-length result.");
        return new FunctionTable(csv.toString(),summary.toString());
    }
    private static void append(StringBuilder b,double x){if(Double.isFinite(x))b.append(x);}
}
