package com.novacalc.app.math;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Advanced-only bounded parameter interpolation for live graph editing.
 * A named parameter is replaced only at token boundaries; never inside names
 * such as tan, asin, or data. Slider values do not mutate graph memory. */
public final class AdvancedParameterSweep {
    private AdvancedParameterSweep() {}
    private static final Pattern PARAM=Pattern.compile("(?<![A-Za-z0-9_])a(?![A-Za-z0-9_])");
    public static String bind(String template,double value) {
        if(template==null||template.length()>600||!Double.isFinite(value)||Math.abs(value)>1e6)
            throw new IllegalArgumentException("Invalid parameter expression or value");
        if(!PARAM.matcher(template).find())throw new IllegalArgumentException("Include parameter a, e.g. a*x^2");
        String constant=String.format(Locale.ROOT,"%.12g",value);
        String replaced=PARAM.matcher(template).replaceAll(Matcher.quoteReplacement("("+constant+")"));
        MathIODocument.parse(replaced);
        return replaced;
    }
    public static String frame(String template,double from,double to,int step,int steps) {
        if(steps<2||steps>200||step<0||step>steps||!Double.isFinite(from)||!Double.isFinite(to)||
            !(to>from)||from< -1e6||to>1e6)
            throw new IllegalArgumentException("Slider bounds or frame invalid");
        return bind(template,from+(to-from)*step/steps);
    }
}
