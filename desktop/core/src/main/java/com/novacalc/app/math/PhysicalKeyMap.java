package com.novacalc.app.math;

/**
 * Single source of truth for the visible secondary legends and their inserted
 * mathematical tokens.  This is deliberately Java-only for JVM regression tests.
 * The ES and CW profiles have separate SHIFT assignments.
 */
public final class PhysicalKeyMap {
    private PhysicalKeyMap() { }

    /** Returns a token to insert, or null when SHIFT performs a command instead. */
    public static String shiftToken(boolean cw, String key) {
        switch(key) {
            case "sin": return "asin(";
            case "cos": return "acos(";
            case "tan": return "atan(";
            case "√": return cw ? "root(" : "cbrt(";
            case "x²": return cw ? "log(" : "^3";
            case "xʸ": return cw ? "^(-1)" : "root(";
            case "x⁻¹": return cw ? null : "!";
            case "log": return "pow10(";
            case "ln": return "exp(";
            case "log□": return cw ? "ln(" : "sigma(";
            case "×10ˣ": return cw ? "z" : "π";
            case "7": return cw ? "π" : null;
            case "8": return cw ? EsScientificToken.euler() : null;
            case "9": return cw ? "i" : null;
            case "4": return cw ? "a" : null;
            case "5": return cw ? "b" : null;
            case "6": return cw ? "c" : null;
            case "1": return cw ? "d" : null;
            case "2": return cw ? "e" : null;
            case "3": return cw ? "f" : null;
            case "(-)": return cw ? "abs(" : "∠";
            case "hyp": return cw ? null : "abs(";
            case "(": return cw ? null : "%";
            case "∫": return cw ? null : "diff(";
            case "Ans": return null; // ES SHIFT Ans is DRG angle-unit selection
            // Original ES SHIFT+× and SHIFT+÷ are the physical nPr/nCr keys.
            // Do not turn SHIFT+× into a power shortcut.
            case "+": return cw ? SexagesimalMath.entry() : "Pol("; // CW SHIFT + plus: DMS entry
            case ")": return ",";
            case "−":case "-": return cw?"-":"Rec("; // ES SHIFT minus: rectangular conversion
            case "×": return cw ? null : "nPr";
            case "÷": return cw ? null : "nCr";
            case "0": return cw ? "x" : "rnd(";
            case ".": return cw ? "y" : PhysicalRandomToken.token();
            case "a b/c": return null;
            default: return null;
        }
    }

    /** Physical top-of-key legends, independently of the current SHIFT state. */
    public static String shiftLegend(boolean cw, String key) {
        switch(key) {
            case "sin": return "sin⁻¹";
            case "cos": return "cos⁻¹";
            case "tan": return "tan⁻¹";
            case "√": return cw ? "ˣ√" : "∛";
            case "x²": return cw ? "log" : "x³";
            case "xʸ": return cw ? "x⁻¹" : "ˣ√";
            case "log": return "10ˣ";
            case "ln": return "eˣ";
            case "log□": return cw ? "ln" : "Σ";
            case "×10ˣ": return cw ? "z" : "π";
            case "7": return cw ? "π" : "CONST";
            case "8": return cw ? "e" : "CONV";
            case "9": return cw ? "i" : "CLR";
            case "(-)": return cw ? "Abs" : "∠";
            case "hyp": return cw ? "" : "Abs";
            case "EXE": return cw ? "≈" : "";
            case "CALC": return "SOLVE";
            case "MODE": return "SETUP";
            case "AC": return "OFF";
            case "DEL": return "INS";
            case "RCL": return "STO";
            case "4": return cw ? "A" : "MATRIX";
            case "5": return cw ? "B" : "VECTOR";
            case "6": return cw ? "C" : "";
            case "2": return cw ? "E" : "CMPLX";
            case "3": return cw ? "F" : "BASE";
            case "0": return cw ? "x" : "Rnd";
            case ".": return cw ? "y" : "Ran#";
            case "1": return cw ? "D" : "STAT";
            case "∫": return cw ? "Σ" : "d/dx";
            case "x⁻¹": return cw ? "" : "x!";
            case "a b/c": return cw ? "mixed" : "d/c";
            case "Ans": return cw ? "" : "DRG▶";
            case "M+": return "M−";
            case "ENG": return cw?"":"←";
            case "S⇔D": return cw?"":"a b/c";
            case "x": return cw ? "QR" : "";
            case "FUNCTION": return "";
            // STYLE is a NovaCalc extension available only in SETTINGS,
            // not an invented physical SHIFT legend.
            case "+": return cw ? "°′″" : "Pol";
            case "−":case "-": return cw?"(−)":"Rec";
            case ")": return ",";
            case "(": return cw ? "=" : "%";
            case "×": return cw ? "" : "nPr";
            case "÷": return cw ? "" : "nCr";
            case "HOME": return "";
            case "SETTINGS": return "";
            default: return "";
        }
    }

    public static String alphaLegend(boolean cw,String key) {
        if(cw)return "";
        switch(key){
            case "CALC":return "=";
            case "a b/c":return ":";
            case ".":return "RanInt";
            case "×10ˣ":return "e";
            case "(-)":return "A";
            case "°′″":return "B";
            case "hyp":return "C";
            case "sin":return "D";
            case "cos":return "E";
            case "tan":return "F";
            case ")":return "X";
            case "S⇔D":return "Y";
            case "M+":return "M";
            default:return "";
        }
    }
    /** ES STO/RCL keys are physical red-label keys: ALPHA is not pressed after STO. */
    public static String esMemoryLetter(String physicalKey) {
        String key=alphaToken(physicalKey);
        if(key==null || !("abcdefxym".contains(key)))return null;
        return key;
    }

    public static String alphaToken(String key) {
        switch(key){
            case "CALC":return "=";
            case "a b/c":return ":";
            case ".":return "ranint(";
            case "×10ˣ":return EsScientificToken.euler();
            case "(-)":return "a";
            case "°′″":return "b";
            case "hyp":return "c";
            case "sin":return "d";
            case "cos":return "e";
            case "tan":return "f";
            case ")":return "x";
            case "S⇔D":return "y";
            case "M+":return "m";
            default:return null;
        }
    }
}
