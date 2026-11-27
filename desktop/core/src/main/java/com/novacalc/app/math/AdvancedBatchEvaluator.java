package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Offline, bounded batch calculations for the separate Advanced workspace.
 * Calculator variables are copied; the caller's Ans and registers are not mutated.
 * Individual invalid x values or expression domains become row errors. */
public final class AdvancedBatchEvaluator {
    private AdvancedBatchEvaluator(){}
    public static final int MAX_ROWS=500,MAX_INPUT_CHARS=16000;
    public static final class Row {
        public final String input,display,error;
        public final Double real;
        Row(String in,String result,String reason,Double numeric){input=in;display=result;error=reason;real=numeric;}
        public boolean ok(){return error==null;}
    }
    public static final class Result {
        public final String expression,fingerprint;
        public final List<Row> rows;
        public final int success,failed;
        public final double min,max,mean;
        Result(String e,String hash,List<Row> data){
            expression=e;fingerprint=hash;
            rows=Collections.unmodifiableList(new ArrayList<>(data));
            int ok=0,bad=0,n=0;double minimum=Double.POSITIVE_INFINITY,
                maximum=Double.NEGATIVE_INFINITY,sum=0;
            for(Row row:rows){
                if(row.ok()){
                    ok++;
                    if(row.real!=null){double v=row.real;minimum=Math.min(minimum,v);
                        maximum=Math.max(maximum,v);sum+=v;n++;}
                }else bad++;
            }
            success=ok;failed=bad;min=n==0?Double.NaN:minimum;
            max=n==0?Double.NaN:maximum;mean=n==0?Double.NaN:sum/n;
        }
        public String summary(){
            return "Expression: "+expression+"\nRows: "+rows.size()+" • Passed: "+success+
                " • Errors: "+failed+"\nReal-valued minimum: "+(Double.isNaN(min)?"n/a":min)+
                " • maximum: "+(Double.isNaN(max)?"n/a":max)+
                " • mean: "+(Double.isNaN(mean)?"n/a":mean)+
                "\nInput SHA-256: "+fingerprint;
        }
        public String preview(int limit){
            StringBuilder out=new StringBuilder(summary());
            for(int i=0;i<Math.min(limit,rows.size());i++){
                Row r=rows.get(i);
                out.append("\n").append(i+1).append(". x=").append(r.input)
                    .append(" → ").append(r.ok()?r.display:"ERROR: "+r.error);
            }
            if(rows.size()>limit)out.append("\n… ").append(rows.size()-limit).append(" more (Copy CSV for all rows)");
            return out.toString();
        }
        public String csv(){
            StringBuilder out=new StringBuilder("row,x,result,status,error\n");
            for(int i=0;i<rows.size();i++){
                Row r=rows.get(i);out.append(i+1).append(',').append(escape(r.input))
                    .append(',').append(escape(r.display)).append(',')
                    .append(r.ok()?"OK":"ERROR").append(',')
                    .append(escape(r.error==null?"":r.error)).append('\n');
            }
            return out.toString();
        }
    }
    public static Result evaluate(String expression,String values,Expression.Angle angle,
                                  Map<String,Complex> variables){
        if(expression==null||expression.trim().isEmpty()||expression.length()>1024)
            throw new IllegalArgumentException("Enter a function of x (at most 1024 characters)");
        if(values==null||values.trim().isEmpty()||values.length()>MAX_INPUT_CHARS)
            throw new IllegalArgumentException("Enter x values (at most 16000 characters)");
        if(angle==null)throw new IllegalArgumentException("Angle unit required");
        String[] parts=values.split("[,;\n\r]+",-1);
        List<Row> rows=new ArrayList<>();
        for(String part:parts){
            String input=part.trim();if(input.isEmpty())continue;
            if(rows.size()>=MAX_ROWS)throw new IllegalArgumentException("Maximum "+MAX_ROWS+" x values");
            try{
                double x=Double.parseDouble(input);
                if(!Double.isFinite(x))throw new IllegalArgumentException("Non-finite x");
                Map<String,Complex> vars=variables==null?new HashMap<>():new HashMap<>(variables);
                vars.put("x",Complex.real(x));
                Complex result=Expression.eval(expression,angle,vars);
                if(!Double.isFinite(result.re)||!Double.isFinite(result.im))
                    throw new ArithmeticException("Non-finite output");
                DisplayFormat format=new DisplayFormat();
                String output=format.complex(result);
                rows.add(new Row(input,output,null,Math.abs(result.im)<1e-12?result.re:null));
            }catch(RuntimeException ex){
                String reason=ex.getMessage()==null?"Invalid input or domain":ex.getMessage();
                // Domain errors are data, never executable markup or HTML.
                reason=reason.replace('\n',' ').replace('\r',' ');
                if(reason.length()>120)reason=reason.substring(0,120);
                rows.add(new Row(input,"",reason,null));
            }
        }
        if(rows.isEmpty())throw new IllegalArgumentException("Enter at least one x value");
        return new Result(expression,sha256(expression+"\n"+values+"\n"+angle.name()),rows);
    }
    private static String escape(String text){
        if(text==null)return "";
        if(!text.contains(",")&&!text.contains("\n")&&!text.contains("\""))return text;
        return "\""+text.replace("\"","\"\"")+"\"";
    }
    private static String sha256(String data){
        try{
            byte[] raw=MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder b=new StringBuilder();
            for(byte v:raw)b.append(String.format(Locale.ROOT,"%02x",v&255));
            return b.toString();
        }catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
    }
}
