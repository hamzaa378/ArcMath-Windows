package com.novacalc.desktop;

/** Pure hit geometry for the 420 x 875 Java2D calculator LCD.
 * Rendering and pointer dispatch share these scrolling and cell bounds.
 * Actions are resolved against current state, never old menu snapshots. */
public final class LcdTouchMap {
    private LcdTouchMap(){}
    public static int firstVisible(int selected,int count,int visible){
        if(count<=0||visible<=0)return 0;
        int show=Math.min(count,visible);
        return Math.min(Math.max(0,selected-show+1),count-show);
    }
    public static int menuRow(int y,int selected,int count,boolean hardware){
        int visible=hardware?5:6;
        int step=hardware?19:16;
        int top=hardware?124:135;
        int slot=Math.floorDiv(y-top,step);
        int at=firstVisible(selected,count,visible)+slot;
        return y>=top&&slot>=0&&slot<visible&&at<count?at:-1;
    }
    /** Lists in Advanced workflows share the same 4-row baseline as the renderer. */
    public static int listRow(int y,int selected,int count){
        if(count<=0)return -1;
        int visible=Math.min(4,count);
        int first=firstVisible(selected,count,visible);
        int row=Math.floorDiv(y-131,21);
        int at=first+row;
        return y>=131&&row>=0&&row<visible&&at<count?at:-1;
    }
    /** Android Statistics result taps use first-visible-row offset, not menu selection. */
    public static int statisticsResultRow(int y,int firstVisibleRow,int count){
        int visible=Math.min(6,count);
        if(visible<=0)return -1;
        int slot=Math.floorDiv(y-130,19);
        int first=Math.max(0,Math.min(firstVisibleRow,Math.max(0,count-visible)));
        int at=first+slot;
        return y>=130&&slot>=0&&slot<visible&&at<count?at:-1;
    }
    public static int[] cell(int x,int y,HardwareModeSession.GridData t){
        if(t==null||t.headings.length==0||t.values.length==0)return null;
        int cols=t.headings.length;
        int rows=t.values.length;
        int rowH="Statistics".equals(t.kind)?12:Math.min(19,Math.max(8,78/Math.max(1,rows)));
        int cellW=(384-37-26)/cols;
        int row=Math.floorDiv(y-147,rowH),col=Math.floorDiv(x-63,cellW);
        if(y<147||x<63||row<0||row>=rows||col<0||col>=cols)return null;
        if(x>=63+cellW*cols||y>=147+rowH*rows)return null;
        return new int[]{t.firstRow+row,t.firstColumn+col};
    }
    public static int tableHeader(int x,int y,HardwareModeSession.GridData t){
        if(t==null||!"Table".equals(t.kind)||y<129||y>=147)return -1;
        int cols=t.headings.length;
        if(cols==0)return -1;
        int cellW=(384-37-26)/cols;
        int col=Math.floorDiv(x-63,cellW);
        if(col<0||col>=cols||x>=63+cellW*cols)return -1;
        String h=t.headings[col];
        return "f(x)".equals(h)||"g(x)".equals(h)?col:-1;
    }
}
