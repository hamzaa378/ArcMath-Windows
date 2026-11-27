package com.novacalc.app.math;

/**
 * Presentation-only notation for the physical infix nPr / nCr keys.
 * The AST keeps the unambiguous nPr/nCr tokens; the LCD paints P/C between
 * the n and r values already entered by the user. Never prefill operands.
 */
public final class CombinatoricsNotation {
    private CombinatoricsNotation() { }

    public static String operator(boolean combination) {
        return combination ? "nCr" : "nPr";
    }

    public static String display(String source) {
        if(source == null) return "";
        return source.replace("nPr", "P").replace("nCr", "C")
                     .replace("npr", "P").replace("ncr", "C");
    }
}
