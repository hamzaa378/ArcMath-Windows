package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.List;

/** A calculator LCD number table. ES rows are read-only; CW supports editable x
 * values and row insertion/deletion. The mathematical formulas are evaluated by
 * the Activity, not by the view, so selected cells never change the result. */
public final class NumberTable {
    public static final int BOTH=0, F_ONLY=1, G_ONLY=2;
    private final ArrayList<String[]> rows=new ArrayList<>();
    private final int type;
    private int row=0,col=0;

    public NumberTable(String[][] data,boolean twoFunctions){this(data,twoFunctions?BOTH:F_ONLY);}
    public NumberTable(String[][] data,int tableType){
        if(tableType<BOTH||tableType>G_ONLY)throw new IllegalArgumentException("Table type required");
        if(data==null||data.length==0||data.length>TableDisplayOptions.MAX_EXTENDED)throw new IllegalArgumentException("1 to 500 table rows required");
        type=tableType;
        int cols=columns();
        for(String[] values:data){
            if(values==null||values.length!=cols)throw new IllegalArgumentException("Wrong number-table columns");
            rows.add(copy(values));
        }
    }
    private String[] copy(String[] source){
        if(source==null||source.length!=columns())throw new IllegalArgumentException("Wrong number-table columns");
        String[] next=new String[columns()];
        for(int j=0;j<next.length;j++)next[j]=source[j]==null?"":source[j];
        return next;
    }
    public int rows(){return rows.size();}
    public int columns(){return type==BOTH?3:2;}
    public boolean dual(){return type==BOTH;}
    public int type(){return type;}
    public int row(){return row;}
    public int col(){return col;}
    public String value(int r,int c){return rows.get(r)[c];}
    public String header(int c){return c==0?"x":(type==G_ONLY||c==2)?"g(x)":"f(x)";}
    /** Legacy four-row API for existing calculator-mode regressions. */
    public int firstVisibleRow(){return firstVisibleRow(4);}
    /** Selection-following viewport for the user's chosen LCD row density. */
    public int firstVisibleRow(int capacity){
        if(capacity<1)throw new IllegalArgumentException("Visible capacity must be positive");
        return Math.max(0,Math.min(Math.max(0,rows.size()-capacity),row-1));
    }
    public void select(int r,int c){
        row=Math.max(0,Math.min(rows.size()-1,r));
        col=Math.max(0,Math.min(columns()-1,c));
    }
    public void move(String direction){
        switch(direction){case "UP":select(row-1,col);break;case "DOWN":select(row+1,col);break;
            case "LEFT":select(row,col-1);break;case "RIGHT":select(row,col+1);break;
            default:throw new IllegalArgumentException("Direction required");}
    }
    public void replaceRow(int index,String[] values){rows.set(index,copy(values));}
    public void insertRow(int index,String[] values,int maximum){
        if(maximum<1||rows.size()>=maximum)throw new IllegalArgumentException("Table row limit reached");
        if(index<0||index>rows.size())throw new IllegalArgumentException("Invalid table row");
        rows.add(index,copy(values));select(index,0);
    }
    public void deleteRow(int index){
        if(rows.size()<=1)throw new IllegalArgumentException("Cannot remove the last table row");
        rows.remove(index);select(Math.min(index,rows.size()-1),0);
    }
    public String[][] snapshot(){
        String[][] copy=new String[rows.size()][];
        for(int i=0;i<copy.length;i++)copy[i]=rows.get(i).clone();
        return copy;
    }
}
