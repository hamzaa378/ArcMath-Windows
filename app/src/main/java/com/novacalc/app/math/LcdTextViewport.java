package com.novacalc.app.math;

/**
 * Pure, Unicode-safe LCD paging. Views choose columns from measured glyph width;
 * no digits are thrown away when a value is wider than the physical-style LCD.
 */
public final class LcdTextViewport {
    private LcdTextViewport() {}
    public static final class Page {
        public final String[] lines;
        public final int index, pages;
        public final boolean hasPrevious, hasNext;
        private Page(String[] lines,int index,int pages){
            this.lines=lines;this.index=index;this.pages=pages;
            hasPrevious=index>0;hasNext=index+1<pages;
        }
    }
    public static Page page(String value,int columns,int rows,int requestedPage){
        if(columns<4||rows<1||rows>3)throw new IllegalArgumentException("LCD dimensions");
        if(value==null)value="";
        int length=value.codePointCount(0,value.length());
        int capacity=columns*rows;
        int count=Math.max(1,(length+capacity-1)/capacity);
        int selected=Math.max(0,Math.min(count-1,requestedPage));
        int from=selected*capacity;
        String[] lines=new String[rows];
        for(int r=0;r<rows;r++){
            int a=Math.min(length,from+r*columns);
            int b=Math.min(length,a+columns);
            lines[r]=value.substring(value.offsetByCodePoints(0,a),value.offsetByCodePoints(0,b));
        }
        return new Page(lines,selected,count);
    }
    /** Numeric selected values initially show a short, readable scientific
     * summary where possible. Swipe once to reach the full unabridged value,
     * beginning with its FIRST digit, then continue through the remaining pages.
     */
    public static Page selectedValuePage(String value,int columns,int requestedPage){
        if(value==null)value="";
        Page original=page(value,columns,1,0);
        String summary=LcdNumericPreview.selectedSummary(value,columns);
        if(summary==null)return page(value,columns,1,requestedPage);
        int all=original.pages+1;
        int selected=Math.max(0,Math.min(all-1,requestedPage));
        if(selected==0)return new Page(new String[]{summary},0,all);
        Page full=page(value,columns,1,selected-1);
        return new Page(full.lines,selected,all);
    }

    public static String compactCell(String value,int codepoints){
        if(value==null)return "";
        int length=value.codePointCount(0,value.length());
        if(length<=codepoints)return value;
        if(codepoints<3)throw new IllegalArgumentException("Too narrow");
        int n=codepoints-1;
        return "…"+value.substring(value.offsetByCodePoints(0,length-n));
    }
}
