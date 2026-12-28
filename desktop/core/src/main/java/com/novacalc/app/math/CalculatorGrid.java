package com.novacalc.app.math;

import java.util.function.ToDoubleFunction;

/** A cursor-driven coefficient/matrix/vector editor, independent of Android widgets.
 * Every input cell is edited with calculator keys, never CSV text or a phone keyboard.
 */
public final class CalculatorGrid {
    public final int rows, columns;
    private final String[][] cells;
    private final String[] headings;
    private int row, column;
    private boolean typing;
    private String draft="";
    private int draftCaret;

    public CalculatorGrid(int rows, String... headings) {
        if(rows<1 || rows>4 || headings==null || headings.length<1 || headings.length>9)
            throw new IllegalArgumentException("Grid dimensions out of range");
        this.rows=rows; this.columns=headings.length;this.headings=headings.clone();
        cells=new String[rows][columns];
        for(int r=0;r<rows;r++)for(int c=0;c<columns;c++)cells[r][c]="0";
    }
    public String heading(int col){return headings[col];}
    /** Scrollable four-column LCD viewport, centered on the active coefficient. */
    public int firstVisibleColumn(int width){
        if(width<1)throw new IllegalArgumentException("Visible columns must be positive");
        int shown=Math.min(width,columns);
        return Math.max(0,Math.min(column-1,columns-shown));
    }
    public int row(){return row;}
    public int column(){return column;}
    public boolean editing(){return typing;}
    public int draftCaret(){return typing?draftCaret:0;}
    public String draftTextWithCaret(){return typing?draft.substring(0,draftCaret)+"│"+draft.substring(draftCaret):text(row,column);}
    public void setDraft(String value,int caret){
        if(value==null||value.length()>48||caret<0||caret>value.length())throw new IllegalArgumentException("Invalid cell draft");
        typing=true;draft=value;draftCaret=caret;
    }
    public String text(int r,int c){return r==row&&c==column&&typing?draft:cells[r][c];}
    public void select(int r,int c){
        if(r<0||r>=rows||c<0||c>=columns)throw new IllegalArgumentException("Cell out of bounds");
        commit();row=r;column=c;
    }
    public void move(String direction){
        commit();
        switch(direction){
            case "UP":row=Math.max(0,row-1);break;
            case "DOWN":row=Math.min(rows-1,row+1);break;
            case "LEFT":column=Math.max(0,column-1);break;
            case "RIGHT":column=Math.min(columns-1,column+1);break;
            default:throw new IllegalArgumentException("Unsupported direction");
        }
    }
    /** EXE stores the cell and advances row-major. Returns true at the last cell. */
    public boolean advance(){
        commit();
        if(row==rows-1&&column==columns-1)return true;
        if(++column==columns){column=0;row++;}
        return false;
    }
    public void insert(String token){
        if(token==null||token.isEmpty())return;
        if(!typing){typing=true;draft="";draftCaret=0;}
        if(draft.length()+token.length()>48)throw new IllegalArgumentException("Cell entry too long");
        draft=draft.substring(0,draftCaret)+token+draft.substring(draftCaret);draftCaret+=token.length();
    }
    public void delete(){
        if(!typing){draft=cells[row][column];typing=true;draftCaret=draft.length();}
        if(draftCaret>0){draft=draft.substring(0,draftCaret-1)+draft.substring(draftCaret);draftCaret--;}
    }
    public void clearCell(){typing=true;draft="";draftCaret=0;}
    /** Reset all coefficients to a profile-specific constant (Ratio=1, Equation=0). */
    public void fillAll(String value){
        if(value==null||value.isEmpty())throw new IllegalArgumentException("Invalid initial coefficient");
        for(int r=0;r<rows;r++)for(int c=0;c<columns;c++)cells[r][c]=value;
        row=column=0;typing=false;draft="";draftCaret=0;
    }
    public void clearAll(){
        for(int r=0;r<rows;r++)for(int c=0;c<columns;c++)cells[r][c]="0";
        row=column=0;typing=false;draft="";draftCaret=0;
    }
    public void set(int r,int c,String value){
        if(value==null)throw new IllegalArgumentException("Null cell");
        select(r,c);cells[r][c]=value;typing=false;draft="";draftCaret=0;
    }
    public void discardDraft(){typing=false;draft="";draftCaret=0;}
    public void commit(){
        if(typing){cells[row][column]=draft.trim().isEmpty()?"0":draft;typing=false;draft="";draftCaret=0;}
    }
    public double[][] values(ToDoubleFunction<String> evaluator){
        commit();double[][] values=new double[rows][columns];
        for(int r=0;r<rows;r++)for(int c=0;c<columns;c++){
            double x=evaluator.applyAsDouble(cells[r][c]);
            if(!Double.isFinite(x))throw new IllegalArgumentException("Non-finite value at "+(r+1)+","+(c+1));
            values[r][c]=x;
        }
        return values;
    }
    public void load(double[][] values){
        if(values.length!=rows)throw new IllegalArgumentException("Row mismatch");
        for(int r=0;r<rows;r++){
            if(values[r].length!=columns)throw new IllegalArgumentException("Column mismatch");
            for(int c=0;c<columns;c++){
                if(!Double.isFinite(values[r][c]))throw new IllegalArgumentException("Non-finite value");
                cells[r][c]=Double.toString(values[r][c]);
            }
        }typing=false;draft="";draftCaret=0;row=column=0;
    }
}
