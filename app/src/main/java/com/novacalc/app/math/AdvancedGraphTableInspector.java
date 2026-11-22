package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Read-only synchronized graph and numeric table for Advanced Studio.
 * The UI may trace a selected table row on the owning graph; sampling never
 * changes calculator memory, graph window, formulas or worksheet cells. */
public final class AdvancedGraphTableInspector {
    private AdvancedGraphTableInspector() {}
    public static final int MAX_ROWS=81;
    public static final class Row {
        public final double x;
        public final double[] y;
        Row(double x,double[] y){this.x=x;this.y=y.clone();}
    }
    public static final class Snapshot {
        public final List<String> formulas;
        public final List<Row> rows;
        public final double minX,maxX;
        Snapshot(List<String> formulas,List<Row> rows,double min,double max){
            this.formulas=Collections.unmodifiableList(new ArrayList<>(formulas));
            this.rows=Collections.unmodifiableList(new ArrayList<>(rows));minX=min;maxX=max;
        }
        public String csv(){
            StringBuilder sb=new StringBuilder("x");
            for(int i=0;i<formulas.size();i++)sb.append(",f").append(i+1);
            sb.append('\n');
            for(Row row:rows){sb.append(String.format(Locale.ROOT,"%.15g",row.x));
                for(double y:row.y){sb.append(',');if(Double.isFinite(y))sb.append(String.format(Locale.ROOT,"%.15g",y));}
                sb.append('\n');}
            return sb.toString();
        }
        public String preview(int max){
            StringBuilder b=new StringBuilder("x");
            for(int i=0;i<formulas.size();i++)b.append(" | f").append(i+1);
            b.append('\n');
            int n=Math.min(Math.max(max,0),rows.size());
            for(int i=0;i<n;i++){
                Row r=rows.get(i);b.append(String.format(Locale.ROOT,"%.6g",r.x));
                for(double y:r.y)b.append(" | ").append(Double.isFinite(y)?
                    String.format(Locale.ROOT,"%.6g",y):"undefined");
                b.append('\n');
            }
            return b.toString();
        }
        public int nearestRow(double x){
            if(!Double.isFinite(x))throw new IllegalArgumentException("Finite trace X required");
            int nearest=0;double distance=Double.POSITIVE_INFINITY;
            for(int i=0;i<rows.size();i++){
                double d=Math.abs(rows.get(i).x-x);
                if(d<distance){nearest=i;distance=d;}
            }
            return nearest;
        }
    }
    public static Snapshot sample(EnhancedGraphWorkspace graph,double min,double max,int count){
        if(graph==null)throw new IllegalArgumentException("Add a graph first");
        if(!Double.isFinite(min)||!Double.isFinite(max)||min>=max||count<2||count>MAX_ROWS)
            throw new IllegalArgumentException("Use a finite ascending range and 2..81 rows");
        List<String> formulas=graph.formulas();
        if(formulas.isEmpty())throw new IllegalArgumentException("Add a rectangular function first");
        ArrayList<Row> rows=new ArrayList<>();
        for(int row=0;row<count;row++){
            double x=min+(max-min)*row/(count-1.0);
            double[] values=new double[formulas.size()];
            for(int j=0;j<values.length;j++){
                try{values[j]=graph.value(j,x);}
                catch(ArithmeticException|IllegalArgumentException invalid){values[j]=Double.NaN;}
            }
            rows.add(new Row(x,values));
        }
        return new Snapshot(formulas,rows,min,max);
    }
}
