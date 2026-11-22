package com.novacalc.app.math;

/** NovaCalc-only display density and optional extended TABLE capacity.
 * Physical device capacity is always the default; the extension is opt-in. */
public final class TableDisplayOptions {
    public static final int AUTO=0;
    public static final int MAX_EXTENDED=500;
    private TableDisplayOptions() {}

    public static int visibleRows(int preference, float lcdHeight) {
        if (preference!=AUTO && preference!=4 && preference!=6 &&
                preference!=8 && preference!=10)
            throw new IllegalArgumentException("Visible rows must be Auto, 4, 6, 8 or 10");
        int auto=Math.max(4,Math.min(10,(int)Math.floor((lcdHeight-59f)/16f)));
        return preference==AUTO?auto:preference;
    }
    public static float rowHeight(int visibleRows, float lcdHeight) {
        if (visibleRows<4||visibleRows>10||lcdHeight<150f)
            throw new IllegalArgumentException("Unsupported number table viewport");
        return (lcdHeight-59f)/visibleRows;
    }
    public static int maximumRows(boolean cw, int tableType, int extendedLimit) {
        int physical=TableRange.maxRows(cw,tableType);
        if(extendedLimit==0)return physical;
        if(extendedLimit!=100 && extendedLimit!=250 && extendedLimit!=500)
            throw new IllegalArgumentException("Extended TABLE limit must be 100, 250 or 500");
        return Math.max(physical,extendedLimit);
    }
}
