package com.novacalc.app.math;

import java.math.BigDecimal;

/** Validates ES/CW number table ranges without allocating oversized tables. */
public final class TableRange {
    private TableRange(){}
    public static int maxRows(boolean cw,int type){
        if(!cw)return 30;
        return type==NumberTable.BOTH?30:45;
    }
    public static double[] values(double start,double end,double step,boolean cw,int type){
        if(!Double.isFinite(start)||!Double.isFinite(end)||!Double.isFinite(step)||step<=0||end<start)
            throw new IllegalArgumentException("Start ≤ End, finite values and Step > 0 required");
        return values(start,end,step,cw,type,maxRows(cw,type));
    }
    /** Physical decimal ranges: compare and count the input values exactly,
     * even when two distinct x values would collapse to the same binary64. */
    public static BigDecimal[] decimalValues(BigDecimal start,BigDecimal end,BigDecimal step,int cap,boolean es){
        if(start==null||end==null||step==null||step.signum()<=0||end.compareTo(start)<0||(es&&end.compareTo(start)==0))
            throw new IllegalArgumentException("Start ≤ End (ES: Start < End), finite values and Step > 0 required");
        if(cap<1||cap>TableDisplayOptions.MAX_EXTENDED)throw new IllegalArgumentException("Invalid TABLE capacity");
        BigDecimal difference=end.subtract(start);
        // Do not divide an enormous range by a tiny step until it is known to fit.
        if(difference.compareTo(step.multiply(BigDecimal.valueOf(cap)))>=0)
            throw new IllegalArgumentException("Too many TABLE rows (maximum "+cap+")");
        int n=difference.divideToIntegralValue(step).intValueExact()+1;
        BigDecimal[] values=new BigDecimal[n];
        for(int i=0;i<n;i++)values[i]=start.add(step.multiply(BigDecimal.valueOf(i)));
        return values;
    }
    /** Validates an explicitly selected NovaCalc extension separately from real limits. */
    public static double[] values(double start,double end,double step,boolean cw,int type,int cap){
        if(!Double.isFinite(start)||!Double.isFinite(end)||!Double.isFinite(step)||step<=0||end<start)
            throw new IllegalArgumentException("Start ≤ End, finite values and Step > 0 required");
        if(cap<1||cap>TableDisplayOptions.MAX_EXTENDED)
            throw new IllegalArgumentException("Invalid TABLE capacity");
        double steps=(end-start)/step;
        if(!Double.isFinite(steps)||steps>cap+1)
            throw new IllegalArgumentException("Too many TABLE rows (maximum "+cap+")");
        int n=(int)Math.floor(steps+1e-9)+1;
        if(n<1||n>cap)throw new IllegalArgumentException("Too many TABLE rows");
        double[] values=new double[n];
        for(int i=0;i<n;i++)values[i]=start+i*step;
        return values;
    }
}
