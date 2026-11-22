package com.novacalc.app.math;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

/** Advanced-only editable spreadsheet with live graph() dependency.
 * This is separate from the constrained fx-991CW spreadsheet emulator.
 * No macros, no I/O, bounded recursive calculation, atomic cell edits. */
public final class AdvancedLinkedWorkbook {
    public static final int ROWS=64,COLS=12;
    private final String[][] cells=new String[ROWS][COLS];
    private EnhancedGraphWorkspace graph;
    // History applies ONLY to the Advanced worksheet. References to live graph
    // and geometry are never rolled back or aliased by these snapshots.
    private final ArrayDeque<String[][]> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    private static final int MAX_HISTORY=24;
    private long revision;
    private String[][] capture(){String[][] copy=new String[ROWS][];
        for(int r=0;r<ROWS;r++)copy[r]=cells[r].clone();return copy;}
    private void restore(String[][] copy){rollback(copy);revision++;}
    private void rollback(String[][] copy){for(int r=0;r<ROWS;r++)System.arraycopy(copy[r],0,cells[r],0,COLS);}
    private void remember(String[][] before){
        if(undo.size()==MAX_HISTORY)undo.removeFirst();undo.addLast(before);redo.clear();revision++;
    }
    public long revision(){return revision;}
    public boolean canUndo(){return !undo.isEmpty();}
    public boolean canRedo(){return !redo.isEmpty();}
    public void undo(){if(!canUndo())throw new IllegalArgumentException("No worksheet edits to undo");
        String[][] present=capture();restore(undo.removeLast());if(redo.size()==MAX_HISTORY)redo.removeFirst();redo.addLast(present);}
    public void redo(){if(!canRedo())throw new IllegalArgumentException("No worksheet edits to redo");
        String[][] present=capture();restore(redo.removeLast());if(undo.size()==MAX_HISTORY)undo.removeFirst();undo.addLast(present);}
    private void checkContent(String content){if(content==null||content.length()>350)
        throw new IllegalArgumentException("Maximum 350 characters per cell");}
    private void checkCells(int[][] addresses){for(int[] rc:addresses)
        if(!cells[rc[0]][rc[1]].isEmpty())evaluate(addr(rc[0],rc[1]));}
    private void commit(String[][] before,int[][] changed){
        try{checkCells(changed);remember(before);}catch(RuntimeException invalid){rollback(before);throw invalid;}
    }
    private AdvancedGeometryScene geometry;
    private static final Pattern GEO=Pattern.compile("(?i)geo(x|y)\\(\\s*([A-Za-z][A-Za-z0-9_]{0,11})\\s*\\)");
    private static final Pattern REFERENCE=Pattern.compile("(?i)(?<![A-Z0-9_])\\$?([A-L])\\$?([1-9]|[1-5][0-9]|6[0-4])(?![A-Z0-9_])");
    private static final Pattern GRAPH=Pattern.compile("(?i)graphf\\(\\s*([1-4])\\s*,\\s*(\\$?[A-L]\\$?(?:[1-9]|[1-5][0-9]|6[0-4]))\\s*\\)");
    /** Graph calculus calls use only cell addresses, keeping dependencies live. */
    private static final String CELL_PATTERN="\\$?[A-L]\\$?(?:[1-9]|[1-5][0-9]|6[1-4])";
    private static final Pattern GRAPH_D=Pattern.compile("(?i)graphd\\(\\s*([1-4])\\s*,\\s*("+CELL_PATTERN+")\\s*\\)");
    private static final Pattern GRAPH_I=Pattern.compile("(?i)graphi\\(\\s*([1-4])\\s*,\\s*("+CELL_PATTERN+")\\s*,\\s*("+CELL_PATTERN+")\\s*\\)");
    /** Live statistical functions, evaluated before ordinary address substitution.
     * Blank cells in a statistical range are errors, not silently zero-filled. */
    private static final String RANGE_CELL="\\$?[A-L]\\$?(?:[1-9]|[1-5][0-9]|6[0-4])";
    private static final Pattern STAT_RANGE=Pattern.compile("(?i)(statmean|statsd|statcount|statsum|statmin|statmax|statmedian|statvar|statstderr)\\(\\s*("+RANGE_CELL+")\\s*:\\s*("+RANGE_CELL+")\\s*\\)");
    private static final Pattern STAT_PAIR=Pattern.compile("(?i)(correl|slope|intercept|covar|rsquared)\\(\\s*("+RANGE_CELL+")\\s*:\\s*("+RANGE_CELL+")\\s*,\\s*("+RANGE_CELL+")\\s*:\\s*("+RANGE_CELL+")\\s*\\)");
    /** Prediction from a live least-squares line trained on two worksheet columns.
     * Last argument is the x input cell, not an automatically frozen number. */
    private static final Pattern REG_PRED=Pattern.compile("(?i)regpredict\\(\\s*("+RANGE_CELL+")\\s*:\\s*("+RANGE_CELL+")\\s*,\\s*("+RANGE_CELL+")\\s*:\\s*("+RANGE_CELL+")\\s*,\\s*("+RANGE_CELL+")\\s*\\)");
    private static final Pattern ADDRESS=Pattern.compile("(?i)^([A-L])([1-9]|[1-5][0-9]|6[0-4])$");
    public AdvancedLinkedWorkbook(EnhancedGraphWorkspace g){graph=g;for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)cells[r][c]="";}
    public void attachGraph(EnhancedGraphWorkspace g){graph=g;}
    public void attachGeometry(AdvancedGeometryScene g){geometry=g;}
    public static int[] parseAddress(String address){
        Matcher m=ADDRESS.matcher(address==null?"":address.trim());
        if(!m.matches())throw new IllegalArgumentException("Use cell A1 through L64");
        return new int[]{Integer.parseInt(m.group(2))-1,Character.toUpperCase(m.group(1).charAt(0))-'A'};
    }
    public String raw(String address){int[] rc=parseAddress(address);return cells[rc[0]][rc[1]];}
    public void put(String address,String content){int[] rc=parseAddress(address);checkContent(content);
        String newValue=content.trim();if(cells[rc[0]][rc[1]].equals(newValue))return;
        String[][] before=capture();cells[rc[0]][rc[1]]=newValue;
        commit(before,new int[][]{rc});
    }
    /** Atomic rectangular TSV paste. All destination formulas validate against
     * the final pasted rectangle; a failure leaves every previous cell intact. */
    public int paste(String topLeft,String tsv){
        int[] start=parseAddress(topLeft);
        if(tsv==null||tsv.length()>250000||tsv.isEmpty())throw new IllegalArgumentException("Paste is empty or too large");
        String[] rows=tsv.replace("\r","").split("\n",-1);
        if(rows.length>1&&rows[rows.length-1].isEmpty())rows=java.util.Arrays.copyOf(rows,rows.length-1);
        if(rows.length==0||start[0]+rows.length>ROWS)throw new IllegalArgumentException("Paste exceeds 64 rows");
        List<int[]> changed=new ArrayList<>();String[][] before=capture();
        try{
            for(int r=0;r<rows.length;r++){
                String[] values=rows[r].split("\t",-1);
                if(values.length==0||start[1]+values.length>COLS)throw new IllegalArgumentException("Paste exceeds 12 columns");
                for(int c=0;c<values.length;c++){
                    checkContent(values[c]);int row=start[0]+r,col=start[1]+c;
                    cells[row][col]=values[c].trim();changed.add(new int[]{row,col});
                }
            }
            checkCells(changed.toArray(new int[0][]));remember(before);return changed.size();
        }catch(RuntimeException invalid){rollback(before);throw invalid;}
    }
    private static final Pattern FILL_REF=Pattern.compile("(?i)(?<![A-Z0-9_])([\\$]?)([A-L])([\\$]?)([1-9]|[1-5][0-9]|6[0-4])(?![A-Z0-9_])");
    /** Fill down, adjusting relative references and respecting $ anchors.
     * Normal graphf(1,A2) arguments shift exactly like ordinary formulas. */
    public int fillDown(String from,int throughRow){
        int[] source=parseAddress(from);
        if(throughRow<=source[0]+1||throughRow>ROWS)throw new IllegalArgumentException("End row must follow source and be <=64");
        String template=cells[source[0]][source[1]];
        if(template.isEmpty())throw new IllegalArgumentException("Source cell must not be blank");
        String[][] before=capture();List<int[]> changed=new ArrayList<>();
        try{
            for(int row=source[0]+1;row<throughRow;row++){
                int offset=row-source[0];String shifted=template;
                if(template.startsWith("=")){
                    Matcher m=FILL_REF.matcher(template);StringBuffer out=new StringBuffer();
                    while(m.find()){
                        int referenced=Integer.parseInt(m.group(4));
                        int adjusted=m.group(3).isEmpty()?referenced+offset:referenced;
                        if(adjusted<1||adjusted>ROWS)throw new IllegalArgumentException("Fill reference exceeds worksheet bounds");
                        String replacement=m.group(1)+m.group(2)+m.group(3)+adjusted;
                        m.appendReplacement(out,Matcher.quoteReplacement(replacement));
                    }
                    m.appendTail(out);shifted=out.toString();
                }
                checkContent(shifted);cells[row][source[1]]=shifted;changed.add(new int[]{row,source[1]});
            }
            checkCells(changed.toArray(new int[0][]));remember(before);return changed.size();
        }catch(RuntimeException invalid){rollback(before);throw invalid;}
    }
    public String dependencies(String address){
        String formula=raw(address);if(!formula.startsWith("="))return address.toUpperCase(Locale.ROOT)+": literal";
        List<String> refs=new ArrayList<>();Matcher m=FILL_REF.matcher(formula);
        while(m.find()){String ref=m.group(2).toUpperCase(Locale.ROOT)+m.group(4);if(!refs.contains(ref))refs.add(ref);}
        Matcher geo=GEO.matcher(formula);while(geo.find())refs.add("geometry:"+geo.group(2));
        Matcher g=GRAPH.matcher(formula);while(g.find())refs.add("graph:"+g.group(1));
        Matcher gd=GRAPH_D.matcher(formula);while(gd.find())refs.add("graph-derivative:"+gd.group(1));
        Matcher gi=GRAPH_I.matcher(formula);while(gi.find())refs.add("graph-integral:"+gi.group(1));
        if(STAT_RANGE.matcher(formula).find()||STAT_PAIR.matcher(formula).find()||REG_PRED.matcher(formula).find())
            refs.add("live-statistical-range");
        return address.toUpperCase(Locale.ROOT)+" depends on "+(refs.isEmpty()?"expression only":String.join(", ",refs));
    }
    private double[] values(String from,String to,byte[][] marks,double[][] cache){
        int[] start=parseAddress(from.replace("$","")),end=parseAddress(to.replace("$",""));
        if(start[0]>end[0]||start[1]!=end[1]||end[0]-start[0]>62)
            throw new IllegalArgumentException("Statistical range must be one column, increasing, at most 63 rows");
        double[] result=new double[end[0]-start[0]+1];
        for(int i=0;i<result.length;i++){
            int r=start[0]+i,c=start[1];
            if(cells[r][c].isEmpty())throw new IllegalArgumentException("Blank statistical data cell "+addr(r,c));
            result[i]=at(r,c,marks,cache);
        }
        return result;
    }
    private static double stableMean(double[] arr){double origin=arr[0],sum=0;
        for(double x:arr)sum+=x-origin;return origin+sum/arr.length;}
    private static double statistic(String name,double[] a,double[] b){
        String kind=name.toLowerCase(Locale.ROOT);
        if(kind.equals("statcount"))return a.length;
        double mean=stableMean(a);
        if(kind.equals("statmean"))return mean;
        if(kind.equals("statsum"))return mean*a.length;
        if(kind.equals("statmin")){double min=a[0];for(double v:a)min=Math.min(v,min);return min;}
        if(kind.equals("statmax")){double max=a[0];for(double v:a)max=Math.max(v,max);return max;}
        if(kind.equals("statmedian")){double[] sorted=a.clone();Arrays.sort(sorted);
            int n=sorted.length;return (n&1)!=0?sorted[n/2]:sorted[n/2-1]/2+sorted[n/2]/2;}
        if(kind.equals("statvar")||kind.equals("statstderr")){
            if(a.length<2)throw new IllegalArgumentException("Sample variance requires two observations");
            double sum=0;for(double v:a)sum+=(v-mean)*(v-mean);
            double variance=sum/(a.length-1);
            return kind.equals("statstderr")?Math.sqrt(variance/a.length):variance;
        }
        if(kind.equals("statsd")){
            if(a.length<2)throw new IllegalArgumentException("Sample standard deviation requires two observations");
            double sum=0;for(double v:a)sum+=(v-mean)*(v-mean);
            return Math.sqrt(sum/(a.length-1));
        }
        if(b==null||b.length!=a.length||a.length<2)throw new IllegalArgumentException("Paired statistics need 2+ equal rows");
        double mb=stableMean(b),xx=0,yy=0,xy=0;
        for(int i=0;i<a.length;i++){double dx=a[i]-mean,dy=b[i]-mb;
            xx+=dx*dx;yy+=dy*dy;xy+=dx*dy;}
        if(xx<=0||!Double.isFinite(xx))throw new IllegalArgumentException("X values must vary");
        if(kind.equals("slope"))return xy/xx;
        if(kind.equals("intercept"))return mb-(xy/xx)*mean;
        if(kind.equals("covar"))return xy/(a.length-1);
        if(kind.equals("rsquared")){
            if(yy<=0||!Double.isFinite(yy))throw new IllegalArgumentException("Y values must vary");
            return Math.max(0,Math.min(1,xy*xy/(xx*yy)));
        }
        if(yy<=0||!Double.isFinite(yy))throw new IllegalArgumentException("Y values must vary");
        return Math.max(-1,Math.min(1,xy/Math.sqrt(xx*yy)));
    }
    private String expandStatistics(String formula,byte[][] marks,double[][] cache){
        Matcher pred=REG_PRED.matcher(formula);StringBuffer predicted=new StringBuffer();
        while(pred.find()){
            double[] xs=values(pred.group(1),pred.group(2),marks,cache);
            double[] ys=values(pred.group(3),pred.group(4),marks,cache);
            double targetCellValue;
            int[] target=parseAddress(pred.group(5).replace("$",""));
            targetCellValue=at(target[0],target[1],marks,cache);
            double prediction=statistic("intercept",xs,ys)+statistic("slope",xs,ys)*targetCellValue;
            if(!Double.isFinite(prediction))throw new IllegalArgumentException("Nonfinite regression prediction");
            pred.appendReplacement(predicted,Matcher.quoteReplacement("("+prediction+")"));
        }
        pred.appendTail(predicted);
        Matcher pair=STAT_PAIR.matcher(predicted.toString());StringBuffer paired=new StringBuffer();
        while(pair.find()){
            double[] a=values(pair.group(2),pair.group(3),marks,cache);
            double[] b=values(pair.group(4),pair.group(5),marks,cache);
            double computed=statistic(pair.group(1),a,b);
            if(!Double.isFinite(computed))throw new IllegalArgumentException("Nonfinite statistical formula");
            pair.appendReplacement(paired,Matcher.quoteReplacement("("+computed+")"));
        }
        pair.appendTail(paired);
        Matcher single=STAT_RANGE.matcher(paired.toString());StringBuffer result=new StringBuffer();
        while(single.find()){
            double[] data=values(single.group(2),single.group(3),marks,cache);
            double value=statistic(single.group(1),data,null);
            single.appendReplacement(result,Matcher.quoteReplacement("("+value+")"));
        }
        single.appendTail(result);return result.toString();
    }
    public double evaluate(String address){int[] rc=parseAddress(address);return at(rc[0],rc[1],new byte[ROWS][COLS],new double[ROWS][COLS]);}
    private double at(int row,int col,byte[][] marks,double[][] cache){
        if(marks[row][col]==1)throw new IllegalArgumentException("Circular spreadsheet reference at "+addr(row,col));
        if(marks[row][col]==2)return cache[row][col];
        marks[row][col]=1;String raw=cells[row][col];double v;
        if(raw.isEmpty())v=0;
        else if(raw.startsWith("=")){
            String formula=raw.substring(1);if(formula.length()>300)throw new IllegalArgumentException("Formula too long");
            // Statistical ranges are evaluated before ordinary A2 references.
            formula=expandStatistics(formula,marks,cache);
            // Dynamic geometry and graph dependencies expand before cell refs.
            Matcher geoCall=GEO.matcher(formula);StringBuffer geoExpanded=new StringBuffer();
            while(geoCall.find()){
                if(geometry==null)throw new IllegalArgumentException("Geometry scene not attached");
                AdvancedGeometryScene.Point point=geometry.point(geoCall.group(2));
                double coord=geoCall.group(1).equalsIgnoreCase("x")?point.x:point.y;
                geoCall.appendReplacement(geoExpanded,Matcher.quoteReplacement("("+coord+")"));
            }
            geoCall.appendTail(geoExpanded);formula=geoExpanded.toString();
            // Graph derivatives and definite integrals are live worksheet dependencies.
            // Resolve these before ordinary references or graphf calls.
            Matcher integral=GRAPH_I.matcher(formula);StringBuffer integrals=new StringBuffer();
            while(integral.find()){
                if(graph==null)throw new IllegalArgumentException("Graph unavailable for graphi()");
                int ix=Integer.parseInt(integral.group(1))-1;
                if(ix>=graph.formulas().size())throw new IllegalArgumentException("Graph function not found");
                int[] low=parseAddress(integral.group(2).replace("$",""));
                int[] high=parseAddress(integral.group(3).replace("$",""));
                double from=at(low[0],low[1],marks,cache),to=at(high[0],high[1],marks,cache);
                double area=graph.integral(ix,from,to);
                integral.appendReplacement(integrals,Matcher.quoteReplacement("("+area+")"));
            }
            integral.appendTail(integrals);formula=integrals.toString();
            Matcher differential=GRAPH_D.matcher(formula);StringBuffer derivatives=new StringBuffer();
            while(differential.find()){
                if(graph==null)throw new IllegalArgumentException("Graph unavailable for graphd()");
                int ix=Integer.parseInt(differential.group(1))-1;
                if(ix>=graph.formulas().size())throw new IllegalArgumentException("Graph function not found");
                int[] cell=parseAddress(differential.group(2).replace("$",""));
                double x=at(cell[0],cell[1],marks,cache);
                double slope=graph.derivative(ix,x);
                differential.appendReplacement(derivatives,Matcher.quoteReplacement("("+slope+")"));
            }
            differential.appendTail(derivatives);formula=derivatives.toString();
            // Graph calls must be evaluated BEFORE ordinary cell references.
            Matcher graphCall=GRAPH.matcher(formula);StringBuffer graphExpanded=new StringBuffer();
            while(graphCall.find()){
                if(graph==null)throw new IllegalArgumentException("Attach a graph to use graphf()");
                int ix=Integer.parseInt(graphCall.group(1))-1;
                if(ix>=graph.formulas().size())throw new IllegalArgumentException("Graph function "+(ix+1)+" not found");
                int[] rc=parseAddress(graphCall.group(2).replace("$",""));double x=at(rc[0],rc[1],marks,cache);
                double y=graph.value(ix,x);
                if(!Double.isFinite(y))throw new IllegalArgumentException("Graph function undefined at x="+x);
                graphCall.appendReplacement(graphExpanded,Matcher.quoteReplacement("("+Double.toString(y)+")"));
            }
            graphCall.appendTail(graphExpanded);formula=graphExpanded.toString();
            Matcher m=REFERENCE.matcher(formula);StringBuffer expanded=new StringBuffer();
            while(m.find()){
                int r=Integer.parseInt(m.group(2))-1,c=Character.toUpperCase(m.group(1).charAt(0))-'A';
                double referenced=at(r,c,marks,cache);
                m.appendReplacement(expanded,Matcher.quoteReplacement("("+Double.toString(referenced)+")"));
            }
            m.appendTail(expanded);
            Complex result=Expression.eval(expanded.toString(),graph!=null?graph.angleUnit():Expression.Angle.RAD);
            if(!result.finite()||Math.abs(result.im)>1e-10*Math.max(1,Math.abs(result.re)))
                throw new IllegalArgumentException("Spreadsheet result must be real and finite");
            v=result.re;
        }else{
            try{v=Double.parseDouble(raw);}catch(NumberFormatException fail){
                throw new IllegalArgumentException("Numeric cells only; use = for formulas: "+addr(row,col));}
        }
        if(!Double.isFinite(v))throw new ArithmeticException("Nonfinite spreadsheet value");
        marks[row][col]=2;cache[row][col]=v;return v;
    }
    private static String addr(int row,int col){return ""+(char)('A'+col)+(row+1);}
    /** Graph linkage is active, not just copied values: changing A2 or the graph
     * expression automatically recalculates B2=graphf(1,A2). */
    /** Fully linked columns A=x, B=f1(x), C=f1'(x), D=integral.
     * Changes are atomic and recorded in the ordinary worksheet undo log.
     * Domain-limited functions may have blank derivative/area cells. */
    public void sampleGraphCalculus(double from,double to,int rows){
        if(graph==null||graph.formulas().isEmpty())throw new IllegalArgumentException("Add y=f(x) first");
        if(!Double.isFinite(from)||!Double.isFinite(to)||!(to>from)||rows<2||rows>ROWS-1)
            throw new IllegalArgumentException("2–63 rows with an increasing finite interval required");
        String[][] before=capture();String[][] candidate=new String[ROWS][COLS];
        for(int i=0;i<ROWS;i++)java.util.Arrays.fill(candidate[i],"");
        for(int i=0;i<rows;i++){
            int row=i+1;double x=i==rows-1?to:from+(to-from)*i/(rows-1.0);
            if(!Double.isFinite(x))throw new IllegalArgumentException("Nonfinite table coordinate");
            candidate[row][0]=Double.toString(x);
            double y=graph.value(0,x);
            if(Double.isFinite(y))candidate[row][1]="=graphf(1,A"+(row+1)+")";
            try{graph.derivative(0,x);candidate[row][2]="=graphd(1,A"+(row+1)+")";}
            catch(RuntimeException ignored){/* undefined slope at corner */}
            if(i==0)candidate[row][3]="0";
            else try{graph.integral(0,from,x);candidate[row][3]="=graphi(1,$A$2,A"+(row+1)+")";}
            catch(RuntimeException ignored){/* undefined accumulated integral */}
        }
        try{
            rollback(candidate);
            for(int r=1;r<=rows;r++)for(int c=0;c<4;c++)if(!cells[r][c].isEmpty())evaluate(addr(r,c));
            remember(before);
        }catch(RuntimeException invalid){rollback(before);throw invalid;}
    }
    public void sampleGraph(double from,double to,int rows){
        if(graph==null||graph.formulas().isEmpty())throw new IllegalArgumentException("Add y=f(x) to the graph first");
        if(rows<2||rows>ROWS-1||!Double.isFinite(from)||!Double.isFinite(to)||from>=to)
            throw new IllegalArgumentException("2–63 rows and increasing finite range required");
        AdvancedLinkedWorkbook next=new AdvancedLinkedWorkbook(graph);
        for(int i=0;i<rows;i++){
            double x=i==rows-1?to:from+(to-from)*i/(rows-1.0);
            if(!Double.isFinite(x))throw new IllegalArgumentException("Invalid graph sample range");
            next.cells[i+1][0]=Double.toString(x);
            for(int j=0;j<Math.min(4,graph.formulas().size());j++){
                next.cells[i+1][j+1]="=graphf("+(j+1)+",A"+(i+2)+")";
                try{next.evaluate(addr(i+1,j+1));}catch(RuntimeException invalid){
                    // Functions with holes are represented by blank cells, not guessed numbers.
                    next.cells[i+1][j+1]="";
                }
            }
        }
        String[][] before=capture();for(int r=0;r<ROWS;r++)System.arraycopy(next.cells[r],0,cells[r],0,COLS);remember(before);
    }
    /** Link point coordinates LIVE: moving a geometry point changes geox/geoy
     * cell values, and formulas depending on those cells recalculate too. */
    public int linkGeometry(AdvancedGeometryScene source){
        if(source==null||source.points().isEmpty())throw new IllegalArgumentException("Create geometry points first");
        if(source.points().size()>ROWS-1)throw new IllegalArgumentException("Too many geometry points");
        AdvancedLinkedWorkbook fresh=new AdvancedLinkedWorkbook(graph);fresh.attachGeometry(source);
        for(int i=0;i<source.points().size();i++){
            String point=source.points().get(i).id;
            fresh.cells[i+1][0]="=geox("+point+")";
            fresh.cells[i+1][1]="=geoy("+point+")";
            fresh.cells[i+1][2]="=sqrt(A"+(i+2)+"^2+B"+(i+2)+"^2)";
            fresh.evaluate("C"+(i+2));
        }
        geometry=source;
        String[][] before=capture();for(int r=0;r<ROWS;r++)System.arraycopy(fresh.cells[r],0,cells[r],0,COLS);remember(before);
        return source.points().size();
    }
    /** Import numeric XY results produced by a mathematical script or CSV.
     * This copies a table, rather than installing a live source link. */
    public int importXYcsv(String text){
        if(text==null||text.length()>30000)throw new IllegalArgumentException("XY text too large");
        String[] lines=text.trim().split("\r?\n");
        int first=lines.length>0&&lines[0].trim().equalsIgnoreCase("x,y")?1:0;
        if(lines.length-first<2||lines.length-first>ROWS-1)
            throw new IllegalArgumentException("CSV import needs 2–63 XY rows");
        AdvancedLinkedWorkbook fresh=new AdvancedLinkedWorkbook(graph);
        for(int i=first;i<lines.length;i++){
            String[] pair=lines[i].split(",",-1);
            if(pair.length!=2)throw new IllegalArgumentException("Expected x,y on row "+(i+1));
            double x=Double.parseDouble(pair[0].trim()),y=Double.parseDouble(pair[1].trim());
            if(!Double.isFinite(x)||!Double.isFinite(y))throw new IllegalArgumentException("Nonfinite CSV point");
            fresh.cells[i-first+1][0]=Double.toString(x);
            fresh.cells[i-first+1][1]=Double.toString(y);
        }
        String[][] before=capture();for(int r=0;r<ROWS;r++)System.arraycopy(fresh.cells[r],0,cells[r],0,COLS);remember(before);
        return lines.length-first;
    }

    public String preview(int firstRow,int lastRow,int columns){
        if(firstRow<1||lastRow>ROWS||firstRow>lastRow||columns<1||columns>COLS)
            throw new IllegalArgumentException("Invalid preview range");
        StringBuilder b=new StringBuilder();for(int r=firstRow-1;r<lastRow;r++){
            b.append(r+1).append("  ");for(int c=0;c<columns;c++){
                if(c>0)b.append("  |  ");
                if(cells[r][c].isEmpty())b.append("·");else try{b.append(String.format(Locale.US,"%.7g",evaluate(addr(r,c))));}
                catch(RuntimeException error){b.append("ERR");}
            }b.append('\n');
        }return b.toString();
    }
    public String csv(int rows,int columns){
        if(rows<1||rows>ROWS||columns<1||columns>COLS)throw new IllegalArgumentException("CSV size exceeds sheet");
        StringBuilder b=new StringBuilder();for(int c=0;c<columns;c++){if(c>0)b.append(',');b.append((char)('A'+c));}b.append('\n');
        for(int r=0;r<rows;r++){
            for(int c=0;c<columns;c++){
                if(c>0)b.append(',');if(!cells[r][c].isEmpty()){
                    try{b.append(evaluate(addr(r,c)));}catch(RuntimeException bad){b.append("#ERROR");}
                }
            }b.append('\n');
        }return b.toString();
    }
    /** Copy valid XY rows to the graph's scatter series; never mutate original
     * functions, graph slots, physical calculator spreadsheet, or key history. */
    public int publishXY(String xColumn,String yColumn,int firstRow,int lastRow){
        if(graph==null)throw new IllegalArgumentException("No graph attached");
        if(firstRow<1||lastRow>ROWS||firstRow>lastRow)throw new IllegalArgumentException("Invalid row selection");
        int cx=parseAddress(xColumn+"1")[1],cy=parseAddress(yColumn+"1")[1];
        double[] xs=new double[lastRow-firstRow+1],ys=xs.clone();int n=0;
        for(int r=firstRow-1;r<lastRow;r++){
            if(cells[r][cx].isEmpty()||cells[r][cy].isEmpty())continue;
            xs[n]=evaluate(addr(r,cx));ys[n]=evaluate(addr(r,cy));n++;
        }
        if(n<2)throw new IllegalArgumentException("At least two complete XY rows required");
        graph.setScatter(java.util.Arrays.copyOf(xs,n),java.util.Arrays.copyOf(ys,n),false);
        return n;
    }
    /** Versioned self-contained snapshot with checksum; graph reference is
     * deliberately NOT serialized, so the current Advanced graph remains owner. */
    public String save(){try{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
        out.writeUTF("ALW1");int count=0;for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if(!cells[r][c].isEmpty())count++;
        out.writeInt(count);for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if(!cells[r][c].isEmpty()){
            out.writeByte(r);out.writeByte(c);out.writeUTF(cells[r][c]);}
        out.flush();byte[] data=bytes.toByteArray();CRC32 crc=new CRC32();crc.update(data);
        return "ALW1:"+Long.toHexString(crc.getValue())+":"+Base64.getEncoder().encodeToString(data);
    }catch(IOException io){throw new IllegalStateException(io);}}
    public static AdvancedLinkedWorkbook load(String snapshot,EnhancedGraphWorkspace graph){
        try{
            if(snapshot==null||snapshot.length()>350000||!snapshot.startsWith("ALW1:"))throw new IllegalArgumentException("Invalid workbook snapshot");
            String[] part=snapshot.split(":",3);if(part.length!=3)throw new IllegalArgumentException("Truncated workbook");
            byte[] bytes=Base64.getDecoder().decode(part[2]);CRC32 crc=new CRC32();crc.update(bytes);
            if(crc.getValue()!=Long.parseUnsignedLong(part[1],16))throw new IllegalArgumentException("Workbook checksum mismatch");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));if(!"ALW1".equals(in.readUTF()))throw new IllegalArgumentException("Workbook version mismatch");
            int count=in.readInt();if(count<0||count>ROWS*COLS)throw new IllegalArgumentException("Workbook size invalid");
            AdvancedLinkedWorkbook next=new AdvancedLinkedWorkbook(graph);for(int k=0;k<count;k++){
                int r=in.readUnsignedByte(),c=in.readUnsignedByte();String cell=in.readUTF();
                if(r>=ROWS||c>=COLS||cell.length()>350||!next.cells[r][c].isEmpty())throw new IllegalArgumentException("Invalid or duplicate cell");
                next.cells[r][c]=cell;
            }if(in.available()!=0)throw new IllegalArgumentException("Trailing workbook data");return next;
        }catch(IOException|IllegalArgumentException ex){throw new IllegalArgumentException("Invalid workbook: "+ex.getMessage(),ex);}
    }
}
