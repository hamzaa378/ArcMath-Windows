package com.novacalc.desktop;

import com.novacalc.app.math.LcdTextViewport;
/** Physical CW only. Logical coordinates shared by rendering and pointer routing. */
public final class CwLcdPolicy {
    private CwLcdPolicy() {}
    public static final int RESULT_COLUMNS=20, RESULT_ROWS=2;
    public static final int MENU_ROWS=4, MENU_TOP=132, MENU_STEP=28, MENU_LEFT=38, MENU_RIGHT=378;
    public static int firstRow(int selected,int count){return LcdTouchMap.firstVisible(selected,count,MENU_ROWS);}
    public static int rowAt(int x,int y,int selected,int count){
        if(x<MENU_LEFT||x>=MENU_RIGHT||y<MENU_TOP||y>=MENU_TOP+MENU_ROWS*MENU_STEP)return -1;
        int at=firstRow(selected,count)+(y-MENU_TOP)/MENU_STEP;
        return at<count?at:-1;
    }
    public static LcdTextViewport.Page resultPage(String result,int index){
        return LcdTextViewport.page(result,RESULT_COLUMNS,RESULT_ROWS,index);
    }
}
