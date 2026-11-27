package com.novacalc.app.math;

/** Accessible, lossless result-detail text; display wrapping never changes Ans. */
public final class ResultDetailText {
    private ResultDetailText(){}
    public static String compose(String expression,String result,String inputOutput,
                                 String model,boolean isError,int caret,int maxColumns){
        return compose(expression,result,inputOutput,model,isError,caret,maxColumns,null);
    }
    /** The optional full-precision register value is separate from the
     * rounded LCD output; never present it as an exact symbolic expression. */
    public static String compose(String expression,String result,String inputOutput,
                                 String model,boolean isError,int caret,int maxColumns,
                                 String unroundedAns){
        if(maxColumns<8||maxColumns>160)throw new IllegalArgumentException("Invalid line width");
        StringBuilder raw=new StringBuilder();
        raw.append("MODEL: ").append(model==null?"Calculator":model).append('\n');
        if(inputOutput!=null&&!inputOutput.isEmpty())raw.append("FORMAT: ").append(inputOutput).append('\n');
        raw.append("EXPRESSION\n").append(expression==null?"":expression).append('\n');
        raw.append(isError?"ERROR\n":"RESULT\n").append(result==null?"":result.replace("   ","\n")).append('\n');
        if(!isError&&unroundedAns!=null&&!unroundedAns.isEmpty())
            raw.append("STORED NUMERIC ANS\n").append(unroundedAns).append('\n');
        if(isError)raw.append("EDIT CARET: ").append(Math.max(0,caret)+1).append('\n');
        StringBuilder out=new StringBuilder();
        for(String line:raw.toString().split("\n",-1)){
            int start=0,codePoints=line.codePointCount(0,line.length());
            while(codePoints-start>maxColumns){
                int from=line.offsetByCodePoints(0,start);
                int until=line.offsetByCodePoints(0,start+maxColumns);
                out.append(line,from,until).append('\n');start+=maxColumns;
            }
            out.append(line.substring(line.offsetByCodePoints(0,start))).append('\n');
        }
        return out.toString();
    }
}
