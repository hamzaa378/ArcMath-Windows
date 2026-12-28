package com.novacalc.desktop;

import java.util.*;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.math.BigDecimal;

/** Formats an already-solved real inequality without modifying the shared math oracle.
 * CW manual: MathI/MathO shows symbolic shape and substituted bounds;
 * other input/output settings show the symbolic shape and named bounds. */
final class PhysicalInequalityDisplay {
    private PhysicalInequalityDisplay(){}
    static String render(String intervals, boolean mathOutput, DoubleFunction<String> format){
        return renderDecimal(intervals,mathOutput,v->format.apply(v.doubleValue()));
    }
    private static BigDecimal decimal(String raw){return new BigDecimal(raw).stripTrailingZeros();}
    static String renderDecimal(String intervals,boolean mathOutput,Function<BigDecimal,String> format){
        if(intervals.equals("No Solution")||intervals.equals("All Real Numbers"))return intervals;
        List<String[]> bounds=new ArrayList<>();
        TreeSet<BigDecimal> finite=new TreeSet<>();
        for(String part:intervals.split(" ∪ ")){
            if(part.startsWith("{")&&part.endsWith("}")){
                String value=part.substring(1,part.length()-1);
                finite.add(decimal(value));bounds.add(new String[]{"point",value});continue;
            }
            String[] ends=part.substring(1,part.length()-1).split(", ",-1);
            if(ends.length!=2)throw new IllegalArgumentException("Malformed solution interval");
            if(!ends[0].equals("-∞"))finite.add(decimal(ends[0]));
            if(!ends[1].equals("∞"))finite.add(decimal(ends[1]));
            bounds.add(new String[]{"range",ends[0],ends[1],part.startsWith("[")?"≤":"<",part.endsWith("]")?"≤":"<"});
        }
        Map<BigDecimal,String> names=new LinkedHashMap<>();
        int next=0;for(BigDecimal value:finite)names.put(value,Character.toString((char)('a'+next++)));
        List<String> shapes=new ArrayList<>(),values=new ArrayList<>();
        for(String[] b:bounds){
            if(b[0].equals("point")){
                BigDecimal n=decimal(b[1]);shapes.add("x="+names.get(n));values.add("x="+format.apply(n));continue;
            }
            String left=b[1].equals("-∞")?"":names.get(decimal(b[1]));
            String right=b[2].equals("∞")?"":names.get(decimal(b[2]));
            String lv=left.isEmpty()?"":format.apply(decimal(b[1]));
            String rv=right.isEmpty()?"":format.apply(decimal(b[2]));
            shapes.add((left.isEmpty()?"":left+b[3])+"x"+(right.isEmpty()?"":b[4]+right));
            values.add((lv.isEmpty()?"":lv+b[3])+"x"+(rv.isEmpty()?"":b[4]+rv));
        }
        String shape=String.join(", ",shapes);
        if(mathOutput)return shape+"\n"+String.join(", ",values);
        StringJoiner out=new StringJoiner("\n");out.add(shape);
        for(Map.Entry<BigDecimal,String> e:names.entrySet())out.add(e.getValue()+"="+format.apply(e.getKey()));
        return out.toString();
    }
}
