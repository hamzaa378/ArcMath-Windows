package com.novacalc.desktop;

import com.novacalc.app.math.LcdTextViewport;
/** Physical CW only. Logical coordinates shared by rendering and pointer routing. */
public final class CwLcdPolicy {
    private CwLcdPolicy() {}
    public static final int RESULT_COLUMNS=20, RESULT_ROWS=2;
    public static final int MENU_ROWS=4, MENU_TOP=103, MENU_STEP=37, MENU_LEFT=38, MENU_RIGHT=378;
    public static int firstRow(int selected,int count){return LcdTouchMap.firstVisible(selected,count,MENU_ROWS);}
    public static int rowAt(int x,int y,int selected,int count){
        if(x<MENU_LEFT||x>=MENU_RIGHT||y<MENU_TOP||y>=MENU_TOP+MENU_ROWS*MENU_STEP)return -1;
        int at=firstRow(selected,count)+(y-MENU_TOP)/MENU_STEP;
        return at<count?at:-1;
    }
    public static final int VARIABLE_TOP=104,VARIABLE_STEP=28,VARIABLE_MID=208;
    public static boolean variableGrid(String title,int count){return "VARIABLE".equals(title)&&count==9;}
    public static int variableAt(int x,int y,int count){
        if(x<MENU_LEFT||x>=MENU_RIGHT||y<VARIABLE_TOP||y>=VARIABLE_TOP+5*VARIABLE_STEP)return -1;
        int index=(y-VARIABLE_TOP)/VARIABLE_STEP*2+(x>=VARIABLE_MID?1:0);
        return index<count?index:-1;
    }
    public static int variableMove(int selected,String key,int count){
        int target=switch(key){
            case "LEFT" -> selected%2==1?selected-1:selected;
            case "RIGHT" -> selected%2==0?selected+1:selected;
            case "UP" -> selected-2;
            case "DOWN" -> selected+2;
            default -> selected;
        };
        return target>=0&&target<count?target:selected;
    }
    public static LcdTextViewport.Page resultPage(String result,int index){
        return LcdTextViewport.page(result,RESULT_COLUMNS,RESULT_ROWS,index);
    }
}
