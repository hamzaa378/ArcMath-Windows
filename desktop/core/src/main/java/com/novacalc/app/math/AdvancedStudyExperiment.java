package com.novacalc.app.math;
import java.util.Locale;
import java.util.Map;
/** A reproducible Advanced-only parameter study. Sampling is side-effect-free:
 * the caller can preview every row BEFORE changing live graph or worksheet. */
public final class AdvancedStudyExperiment {
    private AdvancedStudyExperiment(){}
    public static final class Result {
        public final String expression,csv,tsv;
        public final double parameter,minY,maxY;
        public final int rows;
        Result(String expr,double p,String csv,String tsv,double low,double high,int n){
            expression=expr;parameter=p;this.csv=csv;this.tsv=tsv;minY=low;maxY=high;rows=n;
        }
        public String summary(){return "f(x) = "+expression+"\na = "+parameter+"\nRows = "+rows+
            "\nY range = ["+minY+", "+maxY+"]\nSource data can be saved as an XY dataset.";}
        public String markdown(String title){
            String safe=title==null?"Advanced study":title.replace('\n',' ').replace('\r',' ').replace('#',' ').trim();
            if(safe.isEmpty()||safe.length()>60)throw new IllegalArgumentException("Invalid report title");
            return "# "+safe+"\n\nExpression: `"+expression+"`\n\nParameter a: "+parameter+
                "\n\nRows: "+rows+"\n\nMinimum y: "+minY+"\nMaximum y: "+maxY+
                "\n\n## Data\n\n```csv\n"+csv+"```\n";
        }
    }
    public static Result sample(String template,double parameter,double from,double to,int rows,
                                Expression.Angle angle,Map<String,Complex> vars){
        if(!Double.isFinite(from)||!Double.isFinite(to)||!(to>from)||Math.abs(from)>1e9||Math.abs(to)>1e9||
            rows<2||rows>63||angle==null)throw new IllegalArgumentException("Sample 2–63 rows over a valid X interval");
        String expression=AdvancedParameterSweep.bind(template,parameter);
        EnhancedGraphWorkspace temp=new EnhancedGraphWorkspace(angle,vars);temp.add(expression);
        StringBuilder csv=new StringBuilder("x,y\n"),tsv=new StringBuilder();
        double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        for(int i=0;i<rows;i++){
            double x=i==rows-1?to:from+(to-from)*i/(rows-1.0);
            if(!Double.isFinite(x))throw new IllegalArgumentException("Nonfinite X at row "+(i+1));
            double y=temp.value(0,x);
            if(!Double.isFinite(y)||Math.abs(y)>1e12)throw new IllegalArgumentException("Undefined or out-of-range Y at row "+(i+1));
            min=Math.min(min,y);max=Math.max(max,y);
            csv.append(Double.toString(x)).append(',').append(Double.toString(y)).append('\n');
            if(i>0)tsv.append('\n');tsv.append(Double.toString(x)).append('\t').append(Double.toString(y));
        }
        return new Result(expression,parameter,csv.toString(),tsv.toString(),min,max,rows);
    }
}
