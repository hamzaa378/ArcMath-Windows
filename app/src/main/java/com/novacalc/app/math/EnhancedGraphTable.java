package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Enhanced-only numerical table linked to an existing graph session.
 * A read-only projection: never stores x, modifies Ans or changes the
 * selected graph window. Undefined/domain values remain NaN in the table. */
public final class EnhancedGraphTable {
    public static final int MIN_ROWS=2, MAX_ROWS=21;
    private EnhancedGraphTable(){}
    public static final class Row {
        public final double x;
        private final double[] y;
        private Row(double x,double[] values){this.x=x;this.y=values.clone();}
        public int columns(){return y.length;}
        public double value(int column){return y[column];}
    }
    public static List<Row> sample(EnhancedGraphWorkspace graph,double start,
                                    double end,int rows){
        if(graph==null)throw new IllegalArgumentException("Graph session required");
        if(graph.formulas().isEmpty())
            throw new IllegalArgumentException("Add a y=f(x) function to use the value table");
        if(rows<MIN_ROWS||rows>MAX_ROWS)
            throw new IllegalArgumentException("Graph table requires 2 to 21 rows");
        double width=end-start;
        if(!Double.isFinite(start)||!Double.isFinite(end)||
           !Double.isFinite(width)||width<=0||width>1e9||
           width/(rows-1)==0||start+width/(rows-1)==start)
            throw new IllegalArgumentException("Finite increasing X range required");
        ArrayList<Row> output=new ArrayList<>();
        for(int i=0;i<rows;i++){
            double x=i==rows-1?end:start+width*i/(rows-1.0);
            double[] values=new double[graph.formulas().size()];
            for(int j=0;j<values.length;j++)values[j]=graph.value(j,x);
            output.add(new Row(x,values));
        }
        return Collections.unmodifiableList(output);
    }
}
