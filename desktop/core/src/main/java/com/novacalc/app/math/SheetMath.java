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
    /** Distinct physical exponent key, so E1 can remain a spreadsheet cell. */
    public static final String SCI_EXPONENT="ᴇ";
    /** Internal one-key E column/variable token next to a coefficient.
     * Unlike ASCII E in imported scientific literals, it cannot be mistaken
     * for the exponent command. Rendered as ordinary E on the physical LCD. */
    public static final String IMPLICIT_E="\uE1A4";
    private static final Pattern CELL=Pattern.compile("(?i)\\b([A-E])([1-9]|[1-3][0-9]|4[0-5])\\b");
    private static final Pattern RANGE=Pattern.compile("(?i)(SUM|MEAN|MIN|MAX)\\(\\s*(\\$?[A-E]\\$?(?:[1-9]|[1-3][0-9]|4[0-5]))\\s*:\\s*(\\$?[A-E]\\$?(?:[1-9]|[1-3][0-9]|4[0-5]))\\s*\\)");
    // Original fx-991CW capacity is 1,700 bytes. The later CW+ model
    // documents 2,380; NovaCalc's CW profile targets the original model.
    private static final int MEMORY_BYTES=1700;
    // Adjacent coefficient (2A1) is a documented implicit product.
    // E immediately after a digit remains scientific-notation syntax.
    private static final Pattern REFERENCE=Pattern.compile("(?i)(?<![A-Z_])(?!(?<=\\d)[Ee])(\\$?)([A-E\\uE1A4])(\\$?)([1-9]|[1-3][0-9]|4[0-5])(?![A-Z0-9_])");
    private final String[][] cells=new String[ROWS][COLS];
    // Auto Calc is independent from Show Cell. When disabled, the previously
    // calculated values of dependent cells are intentionally retained until
    // Recalculate is chosen, matching the CW spreadsheet setting.
    private boolean autoCalc=true;
    // Original CW recalculates on cell edits, not an external variable,
    // f/g or angle change. The Advanced service can keep live context.
    private boolean externalContextRecalcRequired=true;
    private boolean validateCircles=true;
    private boolean staging=false;
    public void setExternalContextRecalcRequired(boolean required){
        externalContextRecalcRequired=required;
        if(required&&autoCalc)recalculate();
    }
    private final Complex[][] cached=new Complex[ROWS][COLS];
    private final boolean[][] hasCache=new boolean[ROWS][COLS];
    public boolean isAutoCalc(){return autoCalc;}
    public void setAutoCalc(boolean enabled){
        if(enabled==autoCalc)return;
        if(!enabled&&!externalContextRecalcRequired)recalculate();
        autoCalc=enabled;
        if(enabled&&externalContextRecalcRequired)recalculate();
    }
    public int recalculate(){
        Complex[][] next=new Complex[ROWS][COLS];
        boolean[][] has=new boolean[ROWS][COLS];
        int populated=0;
        // A recalculation is one coherent evaluation snapshot. Shared
        // dependencies (including Ran#) must not be recomputed differently
        // for each formula that refers to the same cell.
        Map<String,Complex> memo=new HashMap<>();
        for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++){
            if(cells[r][c].isEmpty())continue;
            populated++;
            try{next[r][c]=value(r,c,new boolean[ROWS][COLS],memo);}
            catch(RuntimeException ex){next[r][c]=null;memo.put(cellName(r,c),null);}
            has[r][c]=true;
        }
        for(int r=0;r<ROWS;r++){
            System.arraycopy(next[r],0,cached[r],0,COLS);
            System.arraycopy(has[r],0,hasCache[r],0,COLS);
        }
        return populated;
    }
    /** Returns a displayed (possibly cached) result, rather than forcibly recalculating. */
    public double displayed(String address){return displayedValue(address).re;}
    /** Full cached working result; physical formulas retain their decimal
     * provenance rather than being rounded to binary64 at every cell. */
    public Complex displayedValue(String address){
        int[] rc=address(address);
        if(cells[rc[0]][rc[1]].isEmpty())return Complex.ZERO;
        if(autoCalc&&!externalContextRecalcRequired)return evaluateValue(address);
        if(!hasCache[rc[0]][rc[1]])cacheChangedCell(rc[0],rc[1]);
        Complex result=cached[rc[0]][rc[1]];
        if(result==null||!result.finite())throw new IllegalArgumentException("Spreadsheet ERROR in "+address);
        return result;
    }
    /** Only a directly edited cell changes with Auto Calc Off; dependents stay cached. */
    private void cacheChangedCell(int row,int col){
        hasCache[row][col]=!cells[row][col].isEmpty();
        if(!hasCache[row][col]){cached[row][col]=null;return;}
        try{cached[row][col]=value(row,col,new boolean[ROWS][COLS],externalContextRecalcRequired&&!autoCalc?
            cachedSnapshot(row,col):new HashMap<>());}
        catch(RuntimeException ex){cached[row][col]=null;}
    }
    private static String cellName(int row,int col){return ""+(char)('A'+col)+(row+1);}
    /** A new formula with Auto Calc Off can read the existing calculated
     * values without silently recalculating other cells. */
    private Map<String,Complex> cachedSnapshot(int skipRow,int skipCol){
        Map<String,Complex> values=new HashMap<>();
        for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if((r!=skipRow||c!=skipCol)&&hasCache[r][c]&&!cells[r][c].isEmpty())
            values.put(cellName(r,c),cached[r][c]);
        return values;
    }
    private java.util.function.Supplier<Map<String,Complex>> variables=java.util.Collections::emptyMap;
    private java.util.function.Supplier<Map<String,String>> definitions=java.util.Collections::emptyMap;
    private Expression.Angle angle=Expression.Angle.DEG;
    private java.util.function.Supplier<Expression.Angle> angleSource=()->angle;
    private java.util.function.Supplier<DisplayFormat> numberFormat=DisplayFormat::new;
    public void setNumberFormatContext(java.util.function.Supplier<DisplayFormat> format){numberFormat=java.util.Objects.requireNonNull(format);}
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
        Matcher m=CELL.matcher(address.trim().replace(IMPLICIT_E,"E").toUpperCase(Locale.US));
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
            Complex calculated;
            try{calculated=compute(value,new boolean[ROWS][COLS],externalContextRecalcRequired&&!autoCalc?
                cachedSnapshot(-1,-1):new HashMap<>());}
            catch(RuntimeException ex){cells[rc[0]][rc[1]]=old;throw ex;}
            // Original CW stores a numeric constant to at most ten
            // significant digits, regardless of the number typed.
            if(!calculated.finite())throw new IllegalArgumentException("Invalid spreadsheet constant");
            BigDecimal rounded=decimal(calculated).round(new MathContext(10,RoundingMode.HALF_UP));
            // Ten significant digits round-trip through the old numeric storage
            // format. Use original decimal rounding, never a binary64 tie.
            value=Double.toString(rounded.doubleValue());
        }
        int projected=memoryUsed()-memoryCost(cells[rc[0]][rc[1]])+memoryCost(value);
        if(projected>MEMORY_BYTES)throw new IllegalArgumentException("Spreadsheet Memory ERROR: max 1700 bytes");
        String prior=cells[rc[0]][rc[1]];
        cells[rc[0]][rc[1]]=value;
        if(externalContextRecalcRequired&&validateCircles){
            try{checkCycle(rc[0],rc[1],new byte[ROWS][COLS]);}
            catch(IllegalArgumentException ex){cells[rc[0]][rc[1]]=prior;throw ex;}
        }
        if(autoCalc&&externalContextRecalcRequired&&!staging)recalculate();
        else if(!autoCalc)cacheChangedCell(rc[0],rc[1]);
    }
    /** Firmware counts a function command as one input byte, not its literal name. */
    public static int inputBytes(String value){
        String[] commands={"sqrt(","cbrt(","asinh(","acosh(","atanh(","asin(","acos(","atan(","sinh(","cosh(","tanh(",
            "sin(","cos(","tan(","logab(","logb(","log(","ln(","abs(","sum(","mean(","min(","max(",
            "mixed(","nroot(","root(","intg(","diff(","sigma(","pow10(","exp(","rnd(","ranint(","rand","gcd(","lcm(","f(","g("};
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
            int row=Integer.parseInt(m.group(4))-1,col=Character.toUpperCase(m.group(2).replace(IMPLICIT_E,"E").charAt(0))-'A';
            boolean absCol=!m.group(1).isEmpty(),absRow=!m.group(3).isEmpty();
            if(!absRow)row+=deltaRow;
            if(!absCol)col+=deltaCol;
            // Original fx-991CW substitutes '?' only for the invalid
            // coordinate, retaining the valid coordinate in the formula.
            // The cell's display then shows ERROR; copying itself succeeds.
            String column=col<0||col>=COLS?"?":String.valueOf((char)('A'+col));
            String rowNumber=row<0||row>=ROWS?"?":Integer.toString(row+1);
            // A relative reference can move from D to E after a numeric
            // coefficient (2D1 -> 2E1). Keep reference identity rather than
            // accidentally turning the shifted formula into scientific notation.
            if(!absCol&&column.equals("E")&&m.start()>0&&Character.isDigit(text.charAt(m.start()-1)))column=IMPLICIT_E;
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
        Complex oldSourceCache=cached[source[0]][source[1]],oldDestinationCache=cached[dest[0]][dest[1]];
        boolean oldSourceCached=hasCache[source[0]][source[1]],oldDestinationCached=hasCache[dest[0]][dest[1]];
        cells[source[0]][source[1]]="";
        try{put(to,value);if(!autoCalc)cacheChangedCell(source[0],source[1]);}catch(RuntimeException error){
            cells[source[0]][source[1]]=original;
            cells[dest[0]][dest[1]]=destinationOriginal;
            cached[source[0]][source[1]]=oldSourceCache;hasCache[source[0]][source[1]]=oldSourceCached;
            cached[dest[0]][dest[1]]=oldDestinationCache;hasCache[dest[0]][dest[1]]=oldDestinationCached;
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
        staged.setContext(variables,definitions,angleSource);staged.setNumberFormatContext(numberFormat);
        // Staging evaluates constants with the actual active context,
        // and never updates the live sheet before all writes succeed.
        staged.externalContextRecalcRequired=externalContextRecalcRequired;
        staged.autoCalc=autoCalc;staged.staging=true;
        staged.validateCircles=false;
        for(int row=0;row<ROWS;row++){
            System.arraycopy(cells[row],0,staged.cells[row],0,COLS);
            System.arraycopy(cached[row],0,staged.cached[row],0,COLS);
            System.arraycopy(hasCache[row],0,staged.hasCache[row],0,COLS);
        }
        String expression=input.trim();if(expression.startsWith("="))expression=expression.substring(1);
        for(int row=a[0];row<=b[0];row++)for(int col=a[1];col<=b[1];col++){
            String addr=""+(char)('A'+col)+(row+1);
            String converted=shiftReferences(expression,row-a[0],col-a[1]);
            if(asValue)staged.put(addr,converted);
            else staged.put(addr,"="+converted);
        }
        if(externalContextRecalcRequired){
            byte[][] marks=new byte[ROWS][COLS];
            for(int row=0;row<ROWS;row++)for(int col=0;col<COLS;col++)staged.checkCycle(row,col,marks);
        }
        // Validation and calculation succeeded on a staging sheet. Preserve
        // its exact cache for Auto Calc Off, including explicitly overwritten
        // cells whose formula text did not change. A batch is equivalent to
        // ordered explicit writes, and must not evaluate new formulas twice.
        for(int row=0;row<ROWS;row++){
            System.arraycopy(staged.cells[row],0,cells[row],0,COLS);
            if(!autoCalc){
                System.arraycopy(staged.cached[row],0,cached[row],0,COLS);
                System.arraycopy(staged.hasCache[row],0,hasCache[row],0,COLS);
            }
        }
        if(autoCalc&&externalContextRecalcRequired)recalculate();
    }
    /** Detect reference cycles independently from numeric/domain errors.
     * Invalid copied references still become the documented ERROR cell. */
    private void checkCycle(int row,int col,byte[][] marks){
        if(marks[row][col]==2)return;
        if(marks[row][col]==1)throw new IllegalArgumentException("Circular ERROR: "+(char)('A'+col)+(row+1));
        String input=cells[row][col];
        if(!input.startsWith("=")||input.contains("?")){marks[row][col]=2;return;}
        marks[row][col]=1;
        String expression=input.substring(1);
        Matcher ranges=RANGE.matcher(expression);
        while(ranges.find()){
            int[] a=address(ranges.group(2).replace("$","")),b=address(ranges.group(3).replace("$",""));
            for(int r=Math.min(a[0],b[0]);r<=Math.max(a[0],b[0]);r++)
                for(int c=Math.min(a[1],b[1]);c<=Math.max(a[1],b[1]);c++)checkCycle(r,c,marks);
        }
        Matcher refs=REFERENCE.matcher(expression);
        while(refs.find()){
            int[] addr=address(refs.group(2)+refs.group(4));checkCycle(addr[0],addr[1],marks);
        }
        marks[row][col]=2;
    }
    public int used(){int n=0;for(String[] row:cells)for(String value:row)if(!value.isEmpty())n++;return n;}
    public double evaluate(String cell){return evaluateValue(cell).re;}
    public Complex evaluateValue(String cell){int[] rc=address(cell);return value(rc[0],rc[1],new boolean[ROWS][COLS],new HashMap<>());}
    private static BigDecimal decimal(Complex v){return v.decimalValue()!=null?v.decimalValue():BigDecimal.valueOf(v.re);}
    private String scalarText(Complex v){return externalContextRecalcRequired?decimal(v).toString():Double.toString(v.re);}
    private Complex value(int row,int col,boolean[][] visiting,Map<String,Complex> cached){
        if(cells[row][col].isEmpty())return Complex.ZERO;
        String key=cellName(row,col);
        if(cached.containsKey(key)){
            Complex known=cached.get(key);if(known==null)throw new IllegalArgumentException("Spreadsheet ERROR in "+key);
            return known;
        }
        if(visiting[row][col])throw new IllegalArgumentException("Circular spreadsheet reference: "+key);
        visiting[row][col]=true;
        try{
            Complex result=compute(cells[row][col],visiting,cached);
            cached.put(key,result);return result;
        }finally{visiting[row][col]=false;}
    }
    private Complex compute(String input,boolean[][] visiting,Map<String,Complex> cached){
        String expression=input.startsWith("=")?input.substring(1):input;
        if(expression.isEmpty())throw new IllegalArgumentException("Empty formula");
        if(expression.indexOf('?')>=0)
            throw new IllegalArgumentException("Spreadsheet ERROR: invalid copied reference");
        Matcher range=RANGE.matcher(expression);StringBuffer sb=new StringBuffer();
        while(range.find()){
            int[] a=address(range.group(2).replace("$","")),b=address(range.group(3).replace("$",""));
            int count=0;double agg=0;BigDecimal precise=null;String op=range.group(1).toUpperCase(Locale.US);
            if(op.equals("MIN"))agg=Double.POSITIVE_INFINITY;
            if(op.equals("MAX"))agg=Double.NEGATIVE_INFINITY;
            for(int r=Math.min(a[0],b[0]);r<=Math.max(a[0],b[0]);r++)
                for(int c=Math.min(a[1],b[1]);c<=Math.max(a[1],b[1]);c++){
                    Complex v=value(r,c,visiting,cached);count++;
                    if(externalContextRecalcRequired){
                        BigDecimal d=decimal(v);
                        if(precise==null)precise=d;
                        else precise=switch(op){case "SUM","MEAN"->precise.add(d);case "MIN"->precise.min(d);default->precise.max(d);};
                    }else switch(op){case "SUM":case "MEAN":agg+=v.re;break;case "MIN":agg=Math.min(agg,v.re);break;default:agg=Math.max(agg,v.re);}
                }
            String aggregate;
            if(externalContextRecalcRequired){
                if(op.equals("MEAN"))precise=precise.divide(BigDecimal.valueOf(count),MathContext.DECIMAL128);
                aggregate=scalarText(PhysicalRangePolicy.checked(Complex.physicalDecimal(precise,false),0));
            }else{if(op.equals("MEAN"))agg/=count;aggregate=Double.toString(agg);}
            range.appendReplacement(sb,Matcher.quoteReplacement("("+aggregate+")"));
        }
        range.appendTail(sb);expression=sb.toString();
        Matcher refs=REFERENCE.matcher(expression);sb=new StringBuffer();
        while(refs.find()){
            String name=refs.group(2)+refs.group(4);
            int[] addr=address(name);Complex v=value(addr[0],addr[1],visiting,cached);
            refs.appendReplacement(sb,Matcher.quoteReplacement("("+scalarText(v)+")"));
        }
        refs.appendTail(sb);
        String normalized=sb.toString().replaceAll("(?<=\\d)"+IMPLICIT_E,"*E").replace(IMPLICIT_E,"E").replace(SCI_EXPONENT,"E");
        Complex answer=externalContextRecalcRequired
            ?Expression.evalPhysical(normalized,angleSource.get(),variables.get(),definitions.get(),true,false,numberFormat.get())
            :Expression.eval(normalized,angleSource.get(),variables.get(),definitions.get());
        if(!answer.finite()||(externalContextRecalcRequired?answer.im!=0:Math.abs(answer.im)>1e-10))
            throw new IllegalArgumentException("Spreadsheet result must be finite and real");
        return externalContextRecalcRequired?PhysicalRangePolicy.checked(answer,0):Complex.real(answer.re);
    }
    public String render(int start,int count){
        if(start<1||start>ROWS||count<1||count>ROWS)throw new IllegalArgumentException("Rows out of bounds");
        StringBuilder out=new StringBuilder("row    A            B            C            D            E\n");
        for(int row=start-1;row<Math.min(ROWS,start+count-1);row++){
            out.append(String.format(Locale.US,"%02d   ",row+1));
            for(int c=0;c<COLS;c++){
                String v="·";
                if(!cells[row][c].isEmpty()){
                    try{v=String.format(Locale.US,"%.7g",value(row,c,new boolean[ROWS][COLS],new HashMap<>()).re);}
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
        for(Complex[] row:cached)Arrays.fill(row,null);
    }
}
