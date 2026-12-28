package com.novacalc.app.math;

import java.util.function.Function;
import java.util.function.ToIntFunction;

/** A measured, caret-centered expression window. Atomic encoded calculator
 * commands can expand to several visible glyphs; source length therefore
 * must not serve as physical LCD width. */
public final class LcdDraftViewport {
    private LcdDraftViewport(){}
    public record Window(String text,int start,int end){}
    public static Window fit(String source,int caret,String marker,int width,Function<String,String> show,ToIntFunction<String> measure){
        if(source==null||marker==null||width<=0)throw new IllegalArgumentException("LCD draft geometry");
        caret=Math.max(0,Math.min(source.length(),caret));
        if(caret>0&&caret<source.length()&&Character.isLowSurrogate(source.charAt(caret)))caret--;
        int start=caret,end=caret;
        // Expand either side while the *rendered* line still fits.
        // Near a boundary, prioritize the available neighboring characters;
        // elsewhere, keep the insertion caret naturally near the middle.
        while(start>0||end<source.length()){
            int left=start>0?source.offsetByCodePoints(start,-1):start;
            int right=end<source.length()?source.offsetByCodePoints(end,1):end;
            boolean canLeft=left<start&&measure.applyAsInt(render(source,left,caret,end,marker,show))<=width;
            boolean canRight=right>end&&measure.applyAsInt(render(source,start,caret,right,marker,show))<=width;
            if(!canLeft&&!canRight)break;
            int leftWidth=measure.applyAsInt(show.apply(source.substring(start,caret)));
            int rightWidth=measure.applyAsInt(show.apply(source.substring(caret,end)));
            if(canLeft&&(!canRight||leftWidth<=rightWidth))start=left;
            else end=right;
        }
        return new Window(render(source,start,caret,end,marker,show),start,end);
    }
    private static String render(String source,int start,int caret,int end,String marker,Function<String,String> show){
        return (start>0?"◀":"")+show.apply(source.substring(start,caret))+marker+
            show.apply(source.substring(caret,end))+(end<source.length()?"▶":"");
    }
}
