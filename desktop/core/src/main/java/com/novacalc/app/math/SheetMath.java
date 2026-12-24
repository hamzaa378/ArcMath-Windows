package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Offline 5 x 45 sheet. Numeric cells, arithmetic formula references and rectangular ranges.
 * Limits input to 170 populated cells to reflect the documented fx-991CW resource limit. */
public final class SheetMath {
    public static final int ROWS=45,COLS=5,LIMIT=170;
    private static final Pattern CELL=Pattern.compile("(?i)\\b([A-E])([1-9]|[1-3][0-9]|4[0-5])\\b");
    private static final Pattern RANGE=Pattern.compile("(?i)(SUM|MEAN|MIN|MAX)\\(\\s*(\\$?[A-E]\\$?(?:[1-9]|[1-3][0-9]|4[0-5]))\\s*:\\s*(\\$?[A-E]\\$?(?:[1-9]|[1-3][0-9]|4[0-5]))\\s*\\)");
    // Original fx-991CW capacity is 1,700 bytes. The later CW+ model
    // documents 2,380; NovaCalc's CW profile targets the original model.
    private static final int MEMORY_BYTES=1700;
    private static final Pattern REFERENCE=Pattern.compile("(?i)(?<![A-Z0-9_])(\\$?)([A-E])(\\$?)([1-9]|[1-3][0-9]|4[0-5])(?![A-Z0-9_])");
    private final String[][] cells=new String[ROWS][COLS];
    // Auto Calc is independent from Show Cell. When disabled, the previously
    // calculated values of dependent cells are intentionally retained until
    // Recalculate is chosen, matching the CW spreadsheet setting.
    private boolean autoCalc=true;
    private final double[][] cached=new double[ROWS][COLS];
    private final boolean[][] hasCache=new boolean[ROWS][COLS];
    public boolean isAutoCalc(){return autoCalc;}
    public void setAutoCalc(boolean enabled){
        if(enabled==autoCalc)return;
        if(!enabled)recalculate();
        autoCalc=enabled;
    }
    public int recalculate(){
        double[][] next=new double[ROWS][COLS];
        boolean[][] has=new boolean[ROWS][COLS];
        int populated=0;
        for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++){
            if(cells[r][c].isEmpty())continue;
            populated++;
            try{next[r][c]=value(r,c,new boolean[ROWS][COLS],new HashMap<>());}
            catch(RuntimeException ex){next[r][c]=Double.NaN;}
            has[r][c]=true;
        }
        for(int r=0;r<ROWS;r++){
            System.arraycopy(next[r],0,cached[r],0,COLS);
            System.arraycopy(has[r],0,hasCache[r],0,COLS);
        }
        return populated;
    }
    /** Returns a displayed (possibly cached) result, rather than forcibly recalculating. */
    public double displayed(String address){
        int[] rc=address(address);
        if(cells[rc[0]][rc[1]].isEmpty())return 0;
        if(autoCalc)return evaluate(address);
        if(!hasCache[rc[0]][rc[1]])cacheChangedCell(rc[0],rc[1]);
        double result=cached[rc[0]][rc[1]];
        if(!Double.isFinite(result))throw new IllegalArgumentException("Spreadsheet ERROR in "+address);
        return result;
    }
    /** Only a directly edited cell changes with Auto Calc Off; dependents stay cached. */
    private void cacheChangedCell(int row,int col){
        hasCache[row][col]=!cells[row][col].isEmpty();
        if(!hasCache[row][col])return;
        try{cached[row][col]=value(row,col,new boolean[ROWS][COLS],new HashMap<>());}
        catch(RuntimeException ex){cached[row][col]=Double.NaN;}
    }
    private java.util.function.Supplier<Map<String,Complex>> variables=java.util.Collections::emptyMap;
    private java.util.function.Supplier<Map<String,String>> definitions=java.util.Collections::emptyMap;
    private Expression.Angle angle=Expression.Angle.DEG;
    private java.util.function.Supplier<Expression.Angle> angleSource=()->angle;
    public void setContext(java.util.function.Supplier<Map<String,Complex>> variables,
            java.util.function.Supplier<Map<String,String>> definitions,
            java.util.function.Supplier<Expression.Angle> angleSource){
        this.variables=java.util.Objects.requireNonNull(variables);
        this.definitions=java.util.Objects.requireNonNull(definitions);
        this.angleSource=java.util.Objects.requireNonNull(angleSource);
    }
    public void setAngle(Expression.Angle angle){if(angle==null)throw new IllegalArgumentException("Angle required");this.angle=angle;}
    public SheetMath(){for(String[] row:cells)Arrays.fill(row,"");}
    public static int[] address(String address){
        if(address==null)throw new IllegalArgumentException("Cell address required");
        Matcher m=CELL.matcher(address.trim().toUpperCase(Locale.US));
        if(!m.matches())throw new IllegalArgumentException("Cell must be A1 to E45");
        return new int[]{Integer.parseInt(m.group(2))-1,m.group(1).charAt(0)-'A'};
    }
    public void put(String address,String contents){
        int[] rc=address(address);
        if(contents==null)throw new IllegalArgumentException("Cell content required");
        String value=contents.trim();
        if(inputBytes(value)>49)throw new IllegalArgumentException("Max 49 calculator input bytes per cell");
        if(cells[rc[0]][rc[1]].isEmpty()&&!value.isEmpty()&&used()>=LIMIT)throw new IllegalArgumentException("Maximum 170 populated cells");
        // Casio stores non-formula arithmetic as a constant, evaluated once.
        if(!value.isEmpty()&&!value.startsWith("=")){
            String old=cells[rc[0]][rc[1]];
            // Restore the previous contents on a failing constant evaluation.
            double calculated;
            try{calculated=compute(value,new boolean[ROWS][COLS],new HashMap<>());}
            catch(RuntimeException ex){cells[rc[0]][rc[1]]=old;throw ex;}
            // Original CW stores a numeric constant to at most ten
            // significant digits, regardless of the number typed.
            if(!Double.isFinite(calculated))throw new IllegalArgumentException("Invalid spreadsheet constant");
            value=Double.toString(BigDecimal.valueOf(calculated)
                .round(new MathContext(10,RoundingMode.HALF_UP)).doubleValue());
        }
        int projected=memoryUsed()-memoryCost(cells[rc[0]][rc[1]])+memoryCost(value);
        if(projected>MEMORY_BYTES)throw new IllegalArgumentException("Spreadsheet Memory ERROR: max 1700 bytes");
        cells[rc[0]][rc[1]]=value;
        if(!autoCalc)cacheChangedCell(rc[0],rc[1]);
    }
    /** Firmware counts a function command as one input byte, not its literal name. */
    static int inputBytes(String value){
        String[] commands={"sqrt(","cbrt(","asin(","acos(","atan(","sinh(","cosh(","tanh(",
            "sin(","cos(","tan(","logb(","log(","ln(","abs(","sum(","mean(","min(","max("};
        int units=0;
        for(int i=0;i<value.length();){
            String rest=value.substring(i).toLowerCase(Locale.US);
            int consumed=1;
            for(String command:commands)if(rest.startsWith(command)){
                consumed=command.length();break;
            }
            i+=consumed;units++;
        }
        return units;
    }
    private static int memoryCost(String value){return value.isEmpty()?0:value.startsWith("=")?inputBytes(value)+15:14;}
    public int memoryUsed(){int n=0;for(String[] row:cells)for(String value:row)n+=memoryCost(value);return n;}
    public int availableMemory(){return MEMORY_BYTES-memoryUsed();}
    public String get(String address){int[] p=address(address);return cells[p[0]][p[1]];}
    /** Relative copy: shift A1-style references by source→target row/column delta. */
    public void copy(String from,String to){
        int[] source=address(from),destination=address(to);
        String content=cells[source[0]][source[1]];
        if(content.isEmpty())throw new IllegalArgumentException("Source cell must not be empty");
        put(to,shiftReferences(content,destination[0]-source[0],destination[1]-source[1]));
    }
    /** Fill a rectangular range using the source cell as the formula origin.
     * Changes are validated before any cell is modified (all-or-nothing). */
    public void fill(String from,String bottomRight){
        int[] source=address(from);address(bottomRight);
        String input=cells[source[0]][source[1]];
        if(input.isEmpty())throw new IllegalArgumentException("Source cell must not be empty");
        batchFill(input,from,bottomRight,!input.startsWith("="));
    }
    private static String shiftReferences(String text,int deltaRow,int deltaCol){
        Matcher m=REFERENCE.matcher(text);StringBuffer out=new StringBuffer();
        while(m.find()){
            int row=Integer.parseInt(m.group(4))-1,col=Character.toUpperCase(m.group(2).charAt(0))-'A';
            boolean absCol=!m.group(1).isEmpty(),absRow=!m.group(3).isEmpty();
            if(!absRow)row+=deltaRow;
            if(!absCol)col+=deltaCol;
            // Original fx-991CW substitutes '?' only for the invalid
            // coordinate, retaining the valid coordinate in the formula.
            // The cell's display then shows ERROR; copying itself succeeds.
            String column=col<0||col>=COLS?"?":String.valueOf((char)('A'+col));
            String rowNumber=row<0||row>=ROWS?"?":Integer.toString(row+1);
            String target=(absCol?"$":"")+column+(absRow?"$":"")+rowNumber;
            m.appendReplacement(out,Matcher.quoteReplacement(target));
        }m.appendTail(out);return out.toString();
    }
    /** Cut/paste retains the source formula text and its references unchanged. */
    public void cut(String from,String to){
        int[] source=address(from),dest=address(to);
        if(source[0]==dest[0]&&source[1]==dest[1])return;
        String value=cells[source[0]][source[1]];
        if(value.isEmpty())throw new IllegalArgumentException("Source cell empty");
        String original=cells[source[0]][source[1]];
        String destinationOriginal=cells[dest[0]][dest[1]];
        cells[source[0]][source[1]]="";
        try{put(to,value);if(!autoCalc)cacheChangedCell(source[0],source[1]);}catch(RuntimeException error){
            cells[source[0]][source[1]]=original;
            cells[dest[0]][dest[1]]=destinationOriginal;
            if(!autoCalc){cacheChangedCell(source[0],source[1]);cacheChangedCell(dest[0],dest[1]);}
            throw error;
        }
    }
    /** Fill Formula and Fill Value work on a staged sheet to avoid half-written ranges. */
    public void fillFormula(String formula,String topLeft,String bottomRight){
        batchFill(formula,topLeft,bottomRight,false);
    }
    public void fillValue(String formula,String topLeft,String bottomRight){
        batchFill(formula,topLeft,bottomRight,true);
    }
    private void batchFill(String input,String from,String to,boolean asValue){
        int[] a=address(from),b=address(to);
        if(b[0]<a[0]||b[1]<a[1])throw new IllegalArgumentException("End cell precedes start");
        if(input==null||input.trim().isEmpty())throw new IllegalArgumentException("Enter a formula or value");
        SheetMath staged=new SheetMath();staged.angle=angle;
        for(int row=0;row<ROWS;row++)System.arraycopy(cells[row],0,staged.cells[row],0,COLS);
        String expression=input.trim();if(expression.startsWith("="))expression=expression.substring(1);
        for(int row=a[0];row<=b[0];row++)for(int col=a[1];col<=b[1];col++){
            String addr=""+(char)('A'+col)+(row+1);
            String converted=shiftReferences(expression,row-a[0],col-a[1]);
            if(asValue)staged.put(addr,converted);
            else staged.put(addr,"="+converted);
        }
        for(int row=0;row<ROWS;row++)for(int col=0;col<COLS;col++){
            boolean changed=!cells[row][col].equals(staged.cells[row][col]);
            cells[row][col]=staged.cells[row][col];
            if(changed&&!autoCalc)cacheChangedCell(row,col);
        }
    }
    public int used(){int n=0;for(String[] row:cells)for(String value:row)if(!value.isEmpty())n++;return n;}
    public double evaluate(String cell){int[] rc=address(cell);return value(rc[0],rc[1],new boolean[ROWS][COLS],new HashMap<>());}
    private double value(int row,int col,boolean[][] visiting,Map<String,Double> cached){
        if(cells[row][col].isEmpty())return 0;
        String key=""+(char)('A'+col)+(row+1);
        Double known=cached.get(key);if(known!=null)return known;
        if(visiting[row][col])throw new IllegalArgumentException("Circular spreadsheet reference: "+key);
        visiting[row][col]=true;
        try{
            double result=compute(cells[row][col],visiting,cached);
            cached.put(key,result);return result;
        }finally{visiting[row][col]=false;}
    }
    private double compute(String input,boolean[][] visiting,Map<String,Double> cached){
        String expression=input.startsWith("=")?input.substring(1):input;
        if(expression.isEmpty())throw new IllegalArgumentException("Empty formula");
        if(expression.indexOf('?')>=0)
            throw new IllegalArgumentException("Spreadsheet ERROR: invalid copied reference");
        Matcher range=RANGE.matcher(expression);StringBuffer sb=new StringBuffer();
        while(range.find()){
            int[] a=address(range.group(2).replace("$","")),b=address(range.group(3).replace("$",""));
            int count=0;double agg=0;String op=range.group(1).toUpperCase(Locale.US);
            if(op.equals("MIN"))agg=Double.POSITIVE_INFINITY;
            if(op.equals("MAX"))agg=Double.NEGATIVE_INFINITY;
            for(int r=Math.min(a[0],b[0]);r<=Math.max(a[0],b[0]);r++)
                for(int c=Math.min(a[1],b[1]);c<=Math.max(a[1],b[1]);c++){
                    double v=value(r,c,visiting,cached);count++;
                    switch(op){case "SUM":case "MEAN":agg+=v;break;case "MIN":agg=Math.min(agg,v);break;default:agg=Math.max(agg,v);}
                }
            if(op.equals("MEAN"))agg/=count;
            range.appendReplacement(sb,Matcher.quoteReplacement("("+Double.toString(agg)+")"));
        }
        range.appendTail(sb);expression=sb.toString();
        Matcher refs=REFERENCE.matcher(expression);sb=new StringBuffer();
        while(refs.find()){
            String name=refs.group(2)+refs.group(4);
            int[] addr=address(name);double v=value(addr[0],addr[1],visiting,cached);
            refs.appendReplacement(sb,Matcher.quoteReplacement("("+Double.toString(v)+")"));
        }
        refs.appendTail(sb);
        Complex answer=Expression.eval(sb.toString(),angleSource.get(),variables.get(),definitions.get());
        if(!answer.finite()||Math.abs(answer.im)>1e-10)
            throw new IllegalArgumentException("Spreadsheet result must be finite and real");
        return answer.re;
    }
    public String render(int start,int count){
        if(start<1||start>ROWS||count<1||count>ROWS)throw new IllegalArgumentException("Rows out of bounds");
        StringBuilder out=new StringBuilder("row    A            B            C            D            E\n");
        for(int row=start-1;row<Math.min(ROWS,start+count-1);row++){
            out.append(String.format(Locale.US,"%02d   ",row+1));
            for(int c=0;c<COLS;c++){
                String v="·";
                if(!cells[row][c].isEmpty()){
                    try{v=String.format(Locale.US,"%.7g",value(row,c,new boolean[ROWS][COLS],new HashMap<>()));}
                    catch(RuntimeException ex){v="ERROR";}
                }
                out.append(String.format(Locale.US,"%-13s",v));
            }
            out.append('\n');
        }
        return out.toString();
    }
    public void clear(){
        for(String[] row:cells)Arrays.fill(row,"");
        for(boolean[] row:hasCache)Arrays.fill(row,false);
    }
}
