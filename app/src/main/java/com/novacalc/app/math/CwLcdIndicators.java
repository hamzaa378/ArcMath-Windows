package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The indicator bar of the original fx-991CW, independent from page titles.
 * No Android dependencies; validation can run as a plain JVM test.
 */
public final class CwLcdIndicators {
    private CwLcdIndicators() {}
    public static List<String> visible(boolean shifted, boolean naturalInput,
            String angle, DisplayFormat.Mode numberFormat, boolean engineering,
            boolean polarComplex, boolean historyPrevious, boolean historyNext) {
        if(angle==null || numberFormat==null)throw new IllegalArgumentException("Status settings required");
        ArrayList<String> result=new ArrayList<>();
        if(shifted)result.add("S");
        if(naturalInput)result.add("MATH_IO");
        switch(angle) {
            case "DEG":result.add("D");break;
            case "RAD":result.add("R");break;
            case "GRAD":result.add("G");break;
            // Base-N has no angle-unit status. MainActivity deliberately passes
            // an empty unit; older code treated this valid UI state as fatal,
            // crashing Android's draw pass when CW Base-N was selected.
            case "":break;
            default:throw new IllegalArgumentException("Unknown angle unit: "+angle);
        }
        if(numberFormat==DisplayFormat.Mode.FIX)result.add("FIX");
        if(numberFormat==DisplayFormat.Mode.SCI)result.add("SCI");
        if(engineering)result.add("E");
        result.add(polarComplex?"∠":"i");
        if(historyPrevious)result.add("▲");
        if(historyNext)result.add("▼");
        return Collections.unmodifiableList(result);
    }
}
