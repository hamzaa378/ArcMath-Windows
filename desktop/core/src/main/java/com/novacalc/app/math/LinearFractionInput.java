package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Physical LineIO fraction separator, distinct from the ordinary division key.
 * Two separators form a mixed number rather than two left-associative divisions.
 * Entry stays literal for cursor/replay; normalization happens only for evaluation.
 * The offset map keeps syntax and math-error recovery on the physical input. */
public final class LinearFractionInput {
    public static final String SEPARATOR="┘";
    private static final Pattern FRACTION=Pattern.compile(
        "(?<![0-9A-Za-z.┘])([0-9]+)┘([0-9]+)(?:┘([0-9]+))?(?![0-9A-Za-z.┘])");
    private LinearFractionInput(){}
    public record Normalized(String text,int[] offsets,int sourceLength){
        public int originalOffset(int offset){
            if(offset<0)return offset;
            return offset>=offsets.length?sourceLength:offsets[offset];
        }
    }
    private static void chars(StringBuilder out,ArrayList<Integer> offsets,String source,int begin,int end){
        for(int i=begin;i<end;i++){out.append(source.charAt(i));offsets.add(i);}
    }
    private static void fixed(StringBuilder out,ArrayList<Integer> offsets,String value,int offset){
        out.append(value);for(int i=0;i<value.length();i++)offsets.add(offset);
    }
    public static Normalized mapped(String source){
        if(source==null)throw new IllegalArgumentException("Expression incomplete");
        Matcher m=FRACTION.matcher(source);StringBuilder out=new StringBuilder();ArrayList<Integer> offsets=new ArrayList<>();
        int prior=0;
        while(m.find()){
            int unsupported=source.indexOf(SEPARATOR,prior);
            if(unsupported>=0&&unsupported<m.start())throw new ExpressionFailureLocation.Syntax("Invalid fraction separator or component",unsupported);
            chars(out,offsets,source,prior,m.start());
            int denom=m.group(3)==null?2:3;
            if(m.group(denom).matches("0+"))throw new ExpressionFailureLocation.Math("Division by zero",m.start(denom));
            if(denom==2){
                fixed(out,offsets,"((",m.start(1));
                chars(out,offsets,source,m.start(1),m.end(1));
                fixed(out,offsets,")/(",m.end(1));
                chars(out,offsets,source,m.start(2),m.end(2));
                fixed(out,offsets,"))",m.end());
            }else{
                fixed(out,offsets,"(mixed(",m.start(1));
                chars(out,offsets,source,m.start(1),m.end(1));fixed(out,offsets,",",m.end(1));
                chars(out,offsets,source,m.start(2),m.end(2));fixed(out,offsets,",",m.end(2));
                chars(out,offsets,source,m.start(3),m.end(3));fixed(out,offsets,"))",m.end());
            }
            prior=m.end();
        }
        int unsupported=source.indexOf(SEPARATOR,prior);
        if(unsupported>=0)throw new ExpressionFailureLocation.Syntax("Invalid fraction separator or component",unsupported);
        chars(out,offsets,source,prior,source.length());
        return new Normalized(out.toString(),offsets.stream().mapToInt(Integer::intValue).toArray(),source.length());
    }
    public static String normalize(String source){
        return source==null||!source.contains(SEPARATOR)?source:mapped(source).text();
    }
}
