package com.novacalc.app.ui;

import com.novacalc.app.math.CommercialCalculator;

/** Actual six-column, six-row hardware key map. A plus key spans rows 4-5.
 * Null means a visual spacer, never a clickable key. Pure geometry: no Android APIs.
 */
public final class CommercialKeypadLayout {
    private final String[][] rows;
    private CommercialKeypadLayout(String[][] values){
        rows=new String[6][6];
        for(int r=0;r<6;r++){
            if(values[r].length!=6)throw new IllegalArgumentException("Six key columns are required");
            System.arraycopy(values[r],0,rows[r],0,6);
        }
        validate();
    }
    public static CommercialKeypadLayout forModel(CommercialCalculator.Model model){
        if(model==CommercialCalculator.Model.DJ_120D){
            return new CommercialKeypadLayout(new String[][]{
                {"DISP","GO TO","AUTO REVIEW","CORRECT","▲","▼"},
                {"+/-","M+","M-","MRC","MU","GT"},
                {"AC","7","8","9","%","√"},
                {"▶","4","5","6","×","÷"},
                {"C","1","2","3","+","-"},
                {"0","00","000",".",null,"="}
            });
        }
        if(model==CommercialCalculator.Model.MJ_12D){
            return new CommercialKeypadLayout(new String[][]{
                {null,null,"AUTO REVIEW","CORRECT","▲","▼"},
                {"DISP","▶","+/-","√","MU","GT"},
                {"7","8","9","%","C","AC"},
                {"4","5","6","×","÷","MRC"},
                {"1","2","3","+","-","M-"},
                {"0","00",".",null,"=","M+"}
            });
        }
        throw new IllegalArgumentException("Not a commercial calculator: "+model);
    }
    public String keyAt(int row,int column){
        if(row<0||row>=6||column<0||column>=6)throw new IndexOutOfBoundsException();
        return rows[row][column];
    }
    public int tallPlusColumn(){
        for(int col=0;col<6;col++)if("+".equals(rows[4][col]))return col;
        return -1;
    }
    private void validate(){
        int tall=tallPlusColumn();
        if(tall<0||rows[5][tall]!=null)throw new IllegalStateException("Tall + must span both lower rows");
        int count=0;
        for(int row=0;row<6;row++)for(int col=0;col<6;col++)if("+".equals(rows[row][col]))count++;
        if(count!=1)throw new IllegalStateException("There must be exactly one plus key");
    }
}
