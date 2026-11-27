package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Advanced-only analysis table for an EXISTING graph function. No second
 * expression evaluator, calculator registers, history or workspace writes.
 * Derivatives and areas are numerical estimates, not symbolic proofs.
 */
public final class AdvancedAnalysisLab {
    private AdvancedAnalysisLab() { }
    public static final int MAX_ROWS = 81;

    public static final class Row {
        public final double x, y, slope, signedArea;
        private Row(double x, double y, double slope, double signedArea) {
            this.x = x; this.y = y; this.slope = slope; this.signedArea = signedArea;
        }
    }

    public static final class Report {
        public final String formula;
        public final double from, to;
        private final List<Row> rows;
        private Report(String formula, double from, double to, List<Row> rows) {
            this.formula = formula; this.from = from; this.to = to;
            this.rows = Collections.unmodifiableList(new ArrayList<>(rows));
        }
        public List<Row> rows() { return rows; }
        public double netArea() { return rows.get(rows.size() - 1).signedArea; }
        public String csv() {
            StringBuilder result = new StringBuilder("x,f(x),slope_estimate,signed_area_from_start\n");
            for (Row row : rows) {
                result.append(number(row.x)).append(',').append(number(row.y)).append(',')
                    .append(number(row.slope)).append(',').append(number(row.signedArea)).append('\n');
            }
            return result.toString();
        }
        public String readable() {
            StringBuilder out = new StringBuilder();
            out.append("y = ").append(formula).append('\n')
               .append("Interval: ").append(number(from)).append(" to ").append(number(to))
               .append(" • ").append(rows.size()).append(" rows\n")
               .append("Signed area ≈ ").append(number(netArea())).append("\n\n")
               .append("x    |    f(x)    |    slope    |    area\n");
            for (Row r : rows) {
                out.append(number(r.x)).append("  |  ").append(number(r.y)).append("  |  ")
                   .append(number(r.slope)).append("  |  ").append(number(r.signedArea)).append('\n');
            }
            out.append("\nEstimates only. Undefined slopes show as —; integrals across detected gaps are rejected.");
            return out.toString();
        }
    }

    private static String number(double x) {
        if (!Double.isFinite(x)) return "";
        return String.format(Locale.US, "%.10g", x);
    }
    private static double finiteValue(EnhancedGraphWorkspace graph, int function, double x) {
        double y = graph.value(function, x);
        if (!Double.isFinite(y) || Math.abs(y) > 1e12)
            throw new IllegalArgumentException("Function is undefined or unbounded near x=" + number(x));
        return y;
    }
    private static double slope(EnhancedGraphWorkspace graph, int function, double x, double dx) {
        double h = Math.min(dx / 16, 1e-4 * Math.max(1, Math.abs(x)));
        h = Math.max(h, 1e-8 * Math.max(1, Math.abs(x)));
        if (!Double.isFinite(h) || x + h == x || x - h == x) return Double.NaN;
        double center = graph.value(function, x);
        double left = graph.value(function, x-h);
        double right = graph.value(function, x+h);
        if (!Double.isFinite(left) || !Double.isFinite(center) || !Double.isFinite(right))
            return Double.NaN;
        double l = (center-left)/h, r = (right-center)/h;
        if (!Double.isFinite(l) || !Double.isFinite(r)) return Double.NaN;
        // A cusp or a jump has incompatible one-sided slopes.
        if (Math.abs(l-r) > Math.max(1e-4, 0.025*Math.max(Math.abs(l), Math.abs(r))))
            return Double.NaN;
        return (l+r)/2;
    }
    private static double integralSegment(EnhancedGraphWorkspace graph,int function,double a,double b) {
        final int subIntervals=16; // composite Simpson on each table step
        double h=(b-a)/subIntervals;
        double sum=0;
        double previous=finiteValue(graph,function,a);
        for(int k=0;k<=subIntervals;k++){
            double x=k==subIntervals?b:a+k*h;
            double y= k==0?previous:finiteValue(graph,function,x);
            if(k>0){
                // Pole/jump guard: do not silently integrate a detected discontinuity.
                double middle=finiteValue(graph,function,a+(k-.5)*h);
                double scale=Math.max(1,Math.max(Math.abs(y),Math.abs(previous)));
                if(Math.abs(middle-(previous+y)/2) > 0.8*scale &&
                        Math.abs(y-previous)>scale*.8)
                    throw new IllegalArgumentException("Possible discontinuity near x="+number(x));
            }
            sum+=(k==0||k==subIntervals?1:k%2==0?2:4)*y;
            previous=y;
        }
        double answer=h*sum/3;
        if(!Double.isFinite(answer))throw new IllegalArgumentException("Integral exceeds numeric range");
        return answer;
    }
    public static Report analyze(EnhancedGraphWorkspace graph,int function,
                                 double start,double end,int count) {
        if(graph==null)throw new IllegalArgumentException("Open an Advanced graph first");
        if(function<0||function>=graph.formulas().size())
            throw new IllegalArgumentException("Select an ordinary y=f(x) curve");
        if(!Double.isFinite(start)||!Double.isFinite(end)||!(start<end)||
                !Double.isFinite(end-start)||end-start<1e-8||end-start>1e8)
            throw new IllegalArgumentException("Use a finite increasing interval of width 10^-8 to 10^8");
        if(count<2||count>MAX_ROWS)throw new IllegalArgumentException("Use 2–81 table rows");
        final double step=(end-start)/(count-1);
        String source=graph.formulas().get(function);
        ArrayList<Row> entries=new ArrayList<>();
        double area=0;
        for(int i=0;i<count;i++){
            double x=i==count-1?end:start+i*step;
            double value=finiteValue(graph,function,x);
            if(i>0){
                area+=integralSegment(graph,function,entries.get(i-1).x,x);
                if(!Double.isFinite(area))throw new IllegalArgumentException("Area exceeds numeric range");
            }
            entries.add(new Row(x,value,slope(graph,function,x,step),area));
        }
        return new Report(source,start,end,entries);
    }
}
