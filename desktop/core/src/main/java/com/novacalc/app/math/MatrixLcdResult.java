package com.novacalc.app.math;

/** Display-only CW MatAns grid with a focused, fully inspectable cell.
 * It never alters the mathematical matrix or the saved MatAns register.
 * All coordinates are zero-based; selection is bounded and non-wrapping.
 */
public final class MatrixLcdResult {
    private final String[][] values;
    private int row, col;
    public MatrixLcdResult(String[][] values) {
        if(values==null||values.length<1||values.length>4||values[0]==null||
                values[0].length<1||values[0].length>4)
            throw new IllegalArgumentException("CW Matrix result must be 1–4 rows and columns");
        int n=values[0].length;
        this.values=new String[values.length][n];
        for(int r=0;r<values.length;r++) {
            if(values[r]==null||values[r].length!=n)throw new IllegalArgumentException("Ragged matrix");
            for(int c=0;c<n;c++) {
                if(values[r][c]==null||values[r][c].isBlank())
                    throw new IllegalArgumentException("Missing matrix entry");
                this.values[r][c]=values[r][c];
            }
        }
    }
    public int rows(){return values.length;}
    public int columns(){return values[0].length;}
    public int row(){return row;}
    public int column(){return col;}
    public void select(int r,int c){if(r<0||r>=rows()||c<0||c>=columns())
        throw new IllegalArgumentException("Matrix cell out of range");row=r;col=c;}
    public void move(String key){
        switch(key){
            case "UP":row=Math.max(0,row-1);break;
            case "DOWN":row=Math.min(rows()-1,row+1);break;
            case "LEFT":col=Math.max(0,col-1);break;
            case "RIGHT":col=Math.min(columns()-1,col+1);break;
            default:throw new IllegalArgumentException("Invalid matrix direction");
        }
    }
    public String value(int r,int c){if(r<0||r>=rows()||c<0||c>=columns())
        throw new IllegalArgumentException("Matrix cell out of range");return values[r][c];}
    public String selectedValue(){return value(row,col);}
    /** Never hide the sign or silently truncate digits without an ellipsis.
     * The selected cell's complete text remains accessible separately. */
    public static String compact(String value,int maxChars){
        if(value==null||maxChars<3)throw new IllegalArgumentException("Invalid compact value");
        if(value.length()<=maxChars)return value;
        return value.substring(0,maxChars-1)+"…";
    }
    /** Optional scientific preview for very wide numeric matrix cells. The
     * original compact() contract remains unchanged for legacy menus. */
    public static String numericPreview(String value,int maxChars){
        if(value==null||maxChars<3)throw new IllegalArgumentException("Invalid matrix preview");
        return LcdNumericPreview.compactCell(value,maxChars);
    }
}
