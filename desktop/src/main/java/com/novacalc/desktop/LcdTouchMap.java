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
    public static int esStatisticsMenuRow(int x,int y,int count){
        if(x<38||x>=380||y<115||y>=115+31*4)return -1;
        int item=2*((y-115)/31)+(x>=210?1:0);
        return item<count?item:-1;
    }
    // Screen coordinates scaled from the physical Table/STAT LCD images.
    // Use the same boundaries for paint and hit-testing.
    public record DataGrid(int left,int top,int index,int column,int heading,int row){
        public int x(int col){return left+index+col*column;}
        public int y(int slot){return top+heading+slot*row;}
    }
    public static boolean compactPhysicalData(HardwareModeSession.GridData t,boolean physical){
        return physical&&("Statistics".equals(t.kind)||"Table".equals(t.kind));
    }
    public static DataGrid dataGrid(HardwareModeSession.GridData t,boolean physical){
        if(compactPhysicalData(t,physical)){
            boolean classic=t.context.startsWith("ES");
            return classic?new DataGrid(48,111,34,93,20,27):new DataGrid(37,111,37,72,19,20);
        }
        // Original CW Spreadsheet uses shaded row/column headers and
        // four 20-unit rows, occupying the LCD immediately below status.
        if(physical&&"Spreadsheet".equals(t.kind))return new DataGrid(37,111,34,75,19,20);
        if(physical&&"Distribution".equals(t.kind))return new DataGrid(38,111,35,72,19,20);
        int index="Spreadsheet".equals(t.kind)?23:26;
        int rows=Math.max(1,t.values.length);
        return new DataGrid(37,129,index,(384-37-index)/Math.max(1,t.headings.length),18,
            "Statistics".equals(t.kind)?12:Math.min(19,Math.max(8,78/rows)));
    }
    public static boolean registerGrid(HardwareModeSession.GridData t,boolean physical){
        return physical&&("Matrix".equals(t.kind)||"Vector".equals(t.kind));
    }
    /** Same bounded bracket body for painting and mouse selection. */
    public static DataGrid registerGridMetrics(HardwareModeSession.GridData t){
        int cols=Math.max(1,t.headings.length),rows=Math.max(1,t.values.length);
        return new DataGrid(68,129,10,Math.min(86,282/cols),0,rows>=4?23:26);
    }
    public static int[] cell(int x,int y,HardwareModeSession.GridData t){return cell(x,y,t,false);}
    public static int[] cell(int x,int y,HardwareModeSession.GridData t,boolean physical){
        if(t==null||t.headings.length==0||t.values.length==0)return null;
        if(physical&&"Math Box".equals(t.kind)&&t.context.contains(":")){
            int row=Math.floorDiv(y-130,20),col=-1;
            if(t.context.startsWith("LIST:")){
                if(x>=38&&x<73)col=0;
                else if(x>=73&&x<383)col=1+(x-73)/Math.max(1,310/(t.headings.length-1));
            }else if(x>=38&&x<221)col=(x-38)/61;
            if(row<0||row>=t.values.length||col<0||col>=t.headings.length)return null;
            return new int[]{t.firstRow+row,t.firstColumn+col};
        }
        DataGrid g=registerGrid(t,physical)?registerGridMetrics(t):dataGrid(t,physical);
        int row=Math.floorDiv(y-g.y(0),g.row()),col=Math.floorDiv(x-g.x(0),g.column());
        if(row<0||row>=t.values.length||col<0||col>=t.headings.length)return null;
        return new int[]{t.firstRow+row,t.firstColumn+col};
    }
    public static int tableHeader(int x,int y,HardwareModeSession.GridData t){return tableHeader(x,y,t,false);}
    public static int tableHeader(int x,int y,HardwareModeSession.GridData t,boolean physical){
        if(t==null||!"Table".equals(t.kind)||t.headings.length==0)return -1;
        DataGrid g=dataGrid(t,physical);
        if(y<g.top()||y>=g.y(0))return -1;
        int col=Math.floorDiv(x-g.x(0),g.column());
        if(col<0||col>=t.headings.length)return -1;
        String h=t.headings[col];
        return "f(x)".equals(h)||"g(x)".equals(h)?col:-1;
    }
}
