package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.List;

/** Physical CW FORMAT choices depend on the type and range of the last result.
 * This pure-Java policy is shared with the future desktop port. */
public final class CwFormatMenu {
    public static final int STANDARD=0, DECIMAL=1, PRIME_FACTOR=2,
        RECTANGULAR=3, POLAR=4, IMPROPER=5, MIXED=6, ENGINEERING=7, SEXAGESIMAL=8;
    private static final String[] LABELS={"Standard","Decimal","Prime Factor",
        "Rectangular Coord","Polar Coord","Improper Fraction",
        "Mixed Fraction","ENG Notation","Sexagesimal"};
    private CwFormatMenu(){}

    /** Mode-aware physical FORMAT policy. Prime factorization belongs to
     * Calculate only, never Equation/Statistics/Base-N, and accepts 2..10^10-1. */
    public static int[] actions(Complex result,String app){
        boolean complexApp="COMPLEX".equals(app);
        boolean calculate="CALCULATE".equals(app);
        return actionsInternal(result,complexApp,calculate);
    }
    public static int[] physicalActions(Complex result,String app,String provenExact){
        if(result==null||!result.finite())return new int[0];
        boolean complex="COMPLEX".equals(app),calculate="CALCULATE".equals(app);
        List<Integer> list=new ArrayList<>();
        if(result.im!=0){
            if(complex){list.add(RECTANGULAR);list.add(POLAR);}
        }else{
            list.add(STANDARD);list.add(DECIMAL);
            boolean integer=result.decimalValue()!=null?result.decimalValue().stripTrailingZeros().scale()<=0:result.re==Math.rint(result.re);
            if(calculate&&integer&&result.re>=2&&result.re<=9_999_999_999d)list.add(PRIME_FACTOR);
            if(complex){list.add(RECTANGULAR);list.add(POLAR);}
            String fraction=FractionMath.convertExact(provenExact,false,null);
            if(fraction==null&&(provenExact==null||!provenExact.contains("√")&&!provenExact.contains("π")))
                fraction=FractionMath.formatPhysical(result,false,null);
            if(!integer&&fraction!=null&&fraction.contains("/")){list.add(IMPROPER);list.add(MIXED);}
            list.add(ENGINEERING);
            if(SexagesimalMath.canFormatPhysical(result))list.add(SEXAGESIMAL);
        }
        return list.stream().mapToInt(Integer::intValue).toArray();
    }
    /** Kept for source compatibility with historical tests of Calculate/Complex. */
    public static int[] actions(Complex result,boolean complexApp){
        return actionsInternal(result,complexApp,!complexApp);
    }
    private static int[] actionsInternal(Complex result,boolean complexApp,boolean calculate){
        if(result==null||!result.finite())return new int[0];
        List<Integer> list=new ArrayList<>();
        if(Math.abs(result.im)>1e-10){
            if(complexApp){list.add(RECTANGULAR);list.add(POLAR);}
        }else{
            list.add(STANDARD);list.add(DECIMAL);
            double n=result.re;
            if(calculate&&n>=2&&n<=9_999_999_999d&&Math.rint(n)==n)list.add(PRIME_FACTOR);
            if(Math.abs(n)<1e10 && n!=Math.rint(n)){
                list.add(IMPROPER);list.add(MIXED);
            }
            if(Double.isFinite(n))list.add(ENGINEERING);
            if(Math.abs(n)<2147483647d)list.add(SEXAGESIMAL);
            if(complexApp){list.add(RECTANGULAR);list.add(POLAR);}
        }
        int[] out=new int[list.size()];
        for(int i=0;i<out.length;i++)out[i]=list.get(i);
        return out;
    }
    public static String[] labels(int[] actions){
        String[] result=new String[actions.length];
        for(int i=0;i<actions.length;i++){
            int action=actions[i];
            if(action<0||action>=LABELS.length)throw new IllegalArgumentException("FORMAT action");
            result[i]=LABELS[action];
        }
        return result;
    }
}
