package com.novacalc.app.math;

import java.util.Locale;
/** An LCD-style table model for the ClassWiz Math Box simulation screens.
 * No Android code: columns, rows and navigation are regression-tested independently. */
public final class MathBoxTable {
    public enum View { LIST, FREQUENCY_SUM, FREQUENCY_DIFF }
    public final CWMath.Simulation source;
    public final View view;
    private int row=0,col=0,physicalFirstRow=0;
    private final boolean physical;
    public MathBoxTable(CWMath.Simulation source,View view){this(source,view,false);}
    public MathBoxTable(CWMath.Simulation source,View view,boolean physical){
        if(source==null||view==null)throw new IllegalArgumentException("Simulation and view required");
        if(view==View.FREQUENCY_DIFF&&(!source.dice||source.units!=2))
            throw new IllegalArgumentException("Two dice required for difference frequency");
        this.source=source;this.view=view;this.physical=physical;if(physical&&view!=View.LIST)col=2;
    }
    public int rows(){return view==View.LIST?source.trials:source.frequency(view==View.FREQUENCY_DIFF).length;}
    public int columns(){
        if(view!=View.LIST)return 3;
        if(source.dice)return source.units==2?5:(source.units==3?5:2);
        return source.units+1+(source.units>1?1:0);
    }
    public String heading(int column){
        requireColumn(column);
        if(view!=View.LIST)return new String[]{view==View.FREQUENCY_DIFF?"Diff":(source.dice?"Sum":"Heads"),"Freq","Rel Fr"}[column];
        if(column==0)return "No.";
        if(column<=source.units)return ""+(char)('A'+column-1);
        if(source.dice&&source.units==2&&column==4)return "Diff";
        return source.dice?"Sum":"Heads";
    }
    public String value(int r,int c){
        if(r<0||r>=rows())throw new IllegalArgumentException("Row out of range");
        requireColumn(c);
        if(view!=View.LIST){
            int[] freq=source.frequency(view==View.FREQUENCY_DIFF);
            int idx=r+source.firstOutcome(view==View.FREQUENCY_DIFF);
            if(c==0)return Integer.toString(idx);
            if(c==1)return Integer.toString(freq[r]);
            return physical?new DisplayFormat(DisplayFormat.Mode.NORM2,4).format(relativeValue(r)):formatFraction(freq[r],source.trials);
        }
        if(c==0)return Integer.toString(r+1);
        if(c<=source.units){
            int value=source.outcomes[r][c-1];
            return source.dice?Integer.toString(value):(value==1?"H":"T");
        }
        if(source.dice&&source.units==2&&c==4)return Integer.toString(source.differenceAt(r));
        return Integer.toString(source.sumAt(r));
    }
    public Complex relativeValue(int r){
        if(view==View.LIST||r<0||r>=rows())throw new IllegalArgumentException("Relative frequency cell required");
        int numerator=source.frequency(view==View.FREQUENCY_DIFF)[r];
        return Complex.physicalDecimal(java.math.BigDecimal.valueOf(numerator),false)
            .div(Complex.physicalDecimal(java.math.BigDecimal.valueOf(source.trials),false));
    }
    public int row(){return row;}
    public int column(){return col;}
    public void move(String key){
        if("UP".equals(key))row=Math.max(0,row-1);
        if("DOWN".equals(key))row=Math.min(rows()-1,row+1);
        if("LEFT".equals(key))col=Math.max(0,col-1);
        if("RIGHT".equals(key))col=Math.min(columns()-1,col+1);
    }
    public int firstVisibleRow(int capacity){
        if(capacity<1)throw new IllegalArgumentException("Capacity must be positive");
        if(physical){
            if(row<physicalFirstRow)physicalFirstRow=row;
            else if(row>=physicalFirstRow+capacity)physicalFirstRow=row-capacity+1;
            return physicalFirstRow=Math.max(0,Math.min(physicalFirstRow,Math.max(0,rows()-capacity)));
        }
        return Math.max(0,Math.min(rows()-capacity,row-1));
    }
    public int firstVisibleColumn(int capacity){
        if(capacity<1)throw new IllegalArgumentException("Capacity must be positive");
        return Math.max(0,Math.min(columns()-capacity,col-1));
    }
    public static String formatFraction(int n,int denominator){
        if(n<0||denominator<=0||n>denominator)throw new IllegalArgumentException("Invalid relative frequency");
        if(n==0)return "0";if(n==denominator)return "1";
        String text=String.format(Locale.US,"%.9f",(double)n/denominator);
        while(text.endsWith("0"))text=text.substring(0,text.length()-1);
        return text.endsWith(".")?text.substring(0,text.length()-1):text;
    }
    private void requireColumn(int col){
        if(col<0||col>=columns())throw new IllegalArgumentException("Column out of range");
    }
}
